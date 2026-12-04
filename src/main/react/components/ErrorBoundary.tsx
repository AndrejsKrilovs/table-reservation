import { Component, type ErrorInfo, type ReactNode } from 'react'

interface Props {
  children: ReactNode
  /** Что показать вместо упавшего поддерева; по умолчанию - сообщение с кнопкой обновления страницы. */
  fallback?: ReactNode
}

/** Ловит исключения при отрисовке поддерева, чтобы вместо пустой страницы показать сообщение. Только классы умеют быть границей ошибок. */
export class ErrorBoundary extends Component<Props, { failed: boolean }> {
  state = { failed: false }

  static getDerivedStateFromError() {
    return { failed: true }
  }

  componentDidCatch(error: Error, info: ErrorInfo) {
    console.error(error, info.componentStack)
  }

  render() {
    if (!this.state.failed) return this.props.children
    if (this.props.fallback !== undefined) return this.props.fallback

    return (
      <main>
        <p className="notice error" role="alert">
          Что-то пошло не так. Попробуйте обновить страницу.
        </p>
        <div className="actions">
          <button type="button" className="primary" onClick={() => window.location.reload()}>
            Обновить
          </button>
        </div>
      </main>
    )
  }
}
