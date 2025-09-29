export interface LoadingState {
  loading: boolean
  error: string | null
}

export interface PaginationInfo {
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}

export interface FilterState {
  category: string | null
  stockStatus: string | null
}

export interface AppTheme {
  primary: string
  secondary: string
  accent: string
  error: string
  warning: string
  info: string
  success: string
}

export interface ResponsiveBreakpoints {
  xs: boolean
  sm: boolean
  md: boolean
  lg: boolean
  xl: boolean
}

export interface ToastMessage {
  id: string
  type: 'success' | 'error' | 'warning' | 'info'
  title: string
  message?: string
  duration?: number
  persistent?: boolean
}

export interface ConfirmDialogOptions {
  title: string
  message: string
  confirmText?: string
  cancelText?: string
  persistent?: boolean
}

export interface BreadcrumbItem {
  title: string
  href?: string
  disabled?: boolean
}