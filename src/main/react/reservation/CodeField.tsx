import type { ChangeEvent } from 'react'
import { Errors } from '../components/Field'

interface Props {
  phone: string
  value: string
  errors?: string[]
  sending: boolean
  sentTo: string | null
  onChange: (e: ChangeEvent<HTMLInputElement>) => void
  onSend: () => void
}

/** Поле «Код из SMS» с кнопкой отправки кода на введённый телефон (номер хранится без кода страны, SMS уходит на +371). */
export const CodeField = ({ phone, value, errors, sending, sentTo, onChange, onSend }: Props) => (
  <div className="field">
    <label htmlFor="code">Код из SMS</label>
    <input
      id="code"
      name="code"
      value={value}
      onChange={onChange}
      placeholder="123456"
      inputMode="numeric"
      maxLength={6}
      autoComplete="one-time-code"
    />
    <button type="button" className="secondary" disabled={sending || phone.length !== 8} onClick={onSend}>
      Получить код
    </button>
    {sentTo && <small>Код отправлен на +371 {sentTo}</small>}
    <Errors messages={errors} />
  </div>
)
