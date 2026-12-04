import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { createRoot } from 'react-dom/client'
import './styles.scss'
import { App } from './App'

// retry выключен: 401 у админа и ошибки проверки - это ответ сервера, а не сбой сети, повторять их незачем
const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } })

const root = document.getElementById('root')
if (!root) throw new Error('В index.html нет элемента #root')

createRoot(root).render(
  <QueryClientProvider client={queryClient}>
    <App />
  </QueryClientProvider>,
)
