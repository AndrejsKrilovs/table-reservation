import axios from 'axios'
import type { MenuBySection } from './menu/types'
import type { BookRequest, Reservation, ReservationsByDate } from './types'

const http = axios.create({ baseURL: '/api/v1' })

export const fetchMenu = async () => (await http.get<MenuBySection>('/menu')).data

export const fetchReservedTables = async (date: string) =>
  (await http.get<number[]>('/reservations', { params: { date } })).data

export const requestCode = (phone: string) => http.post('/verifications', { phone })

export const bookTable = async (reservation: BookRequest) =>
  (await http.post<Reservation>('/reservations', reservation)).data

export const cancelReservation = (phone: string, date: string, code: string) =>
  http.delete(`/reservations/${encodeURIComponent(phone)}/${date}`, { params: { code } })

export const login = (username: string, password: string) =>
  http.post('/login', new URLSearchParams({ username, password }))

export const cancelByAdmin = (phone: string, date: string) =>
  http.delete(`/admin/reservations/${encodeURIComponent(phone)}/${date}`)

export const logout = () => http.post('/logout')

export const fetchReservations = async (start: string, end: string) =>
  (await http.get<ReservationsByDate>('/admin/reservations', { params: { start, end } })).data
