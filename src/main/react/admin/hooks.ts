import { keepPreviousData, useQuery, useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { useState, type SubmitEvent } from 'react'
import { today } from '../components/hooks'
import type { Reservation } from '../types'
import { errorsOf, useAction } from '../useAction'
import { cancelReservation, fetchReservations, login, logout } from '../api'

const RESERVATIONS = ['reservations']

/** Страница админа: вход, период, список броней, отмена и выход. */
export const useAdmin = () => {
  const [start, setStart] = useState(today)
  const [end, setEnd] = useState(today)
  const queryClient = useQueryClient()
  const { busy, errors: actionErrors, run } = useAction()

  // Один запрос и для проверки сессии, и для данных: 401 означает, что администратор не вошёл.
  // Перезапрашивается при смене периода (в том числе когда правая дата подтянулась за левой), после входа и отмены.
  const {
    data: reservations,
    error,
    isPending,
  } = useQuery({
    queryKey: [...RESERVATIONS, start, end],
    queryFn: () => fetchReservations(start, end),
    placeholderData: keepPreviousData, // пока грузится новый период, показываем прежний
  })
  const unauthorized = isAxiosError(error) && error.response?.status === 401
  const loggedIn = unauthorized ? false : isPending ? null : true
  const errors = error && !unauthorized ? { ...errorsOf(error), ...actionErrors } : actionErrors

  const reload = () => queryClient.invalidateQueries({ queryKey: RESERVATIONS })

  // сначала выбирается дата слева; если она оказалась позже даты справа, правую подтягиваем следом
  const changeStart = (value: string) => {
    setStart(value)
    if (end < value) {
      setEnd(value)
    }
  }

  const handleLogout = () => {
    run(async () => {
      await logout()
      await queryClient.resetQueries({ queryKey: RESERVATIONS }) // сессии больше нет: запрос получит 401 и покажет окно входа
    })
  }

  const handleCancel = (r: Reservation) => {
    if (!window.confirm(`Отменить бронь: стол ${r.tableNumber}, ${r.firstName} ${r.lastName}?`)) return
    run(async () => {
      await cancelReservation(r.phone, r.date)
      await reload()
    })
  }

  return { loggedIn, start, end, setEnd, changeStart, reservations, busy, errors, reload, handleLogout, handleCancel }
}

/** Окно входа: логин, пароль и отправка. */
export const useLogin = (onSuccess: () => void) => {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const { busy, errors, run } = useAction()

  const handleSubmit = (event: SubmitEvent<HTMLFormElement>) => {
    event.preventDefault()
    run(async () => {
      await login(username, password)
      onSuccess()
    })
  }

  return { username, setUsername, password, setPassword, busy, errors, handleSubmit }
}
