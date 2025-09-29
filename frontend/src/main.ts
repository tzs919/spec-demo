import { createApp } from 'vue'

// Plugins
import installPlugins from './plugins'

// Main App Component
import App from './App.vue'

// Global Styles
import '@mdi/font/css/materialdesignicons.css'
import './styles/main.css'

// Create Vue app
const app = createApp(App)

// Install all plugins
installPlugins(app)

// Global error handler
app.config.errorHandler = (err, instance, info) => {
  console.error('Global error:', err)
  console.error('Component instance:', instance)
  console.error('Error info:', info)

  // You could send this to an error reporting service
  // errorReporting.captureException(err, { extra: { info } })
}

// Global warning handler (development only)
if (import.meta.env.DEV) {
  app.config.warnHandler = (msg, instance, trace) => {
    console.warn('Vue warning:', msg)
    console.warn('Trace:', trace)
  }
}

// Performance measurement (development only)
if (import.meta.env.DEV) {
  app.config.performance = true
}

// Mount app
app.mount('#app')