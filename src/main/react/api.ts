import axios from 'axios'
import type { MenuBySection } from './menu/types'
import type { Reservation, ReservationsByDate } from './types'

const http = axios.create({ baseURL: '/api/v1' })

export const fetchMenu = async () => (await http.get<MenuBySection>('/menu')).data

export const fetchReservedTables = async (date: string) =>
  (await http.get<number[]>('/reservations', { params: { date } })).data

export const bookTable = async (reservation: Reservation) =>
  (await http.post<Reservation>('/reservations', reservation)).data

export const cancelReservation = (phone: string, date: string) =>
  http.delete(`/reservations/${encodeURIComponent(phone)}/${date}`)

export const login = (username: string, password: string) =>
  http.post('/login', new URLSearchParams({ username, password }))

export const logout = () => http.post('/logout')

export const fetchReservations = async (start: string, end: string) =>
  (await http.get<ReservationsByDate>('/admin/reservations', { params: { start, end } })).data
