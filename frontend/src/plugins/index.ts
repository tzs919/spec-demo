import type { App } from 'vue'

// Plugin imports
import vuetify from './vuetify'
import { pinia } from './pinia'
import router from '@/router'
import installGlobalComponents from './components'

// Install all plugins
export function installPlugins(app: App) {
  // Core plugins
  app.use(pinia)
  app.use(router)
  app.use(vuetify)

  // Global components
  installGlobalComponents(app)
}

// Individual plugin exports for selective usage
export {
  vuetify,
  pinia,
  router,
  installGlobalComponents
}

export default installPlugins