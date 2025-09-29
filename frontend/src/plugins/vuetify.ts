import 'vuetify/styles'
import { createVuetify, type ThemeDefinition } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'
import { aliases, mdi } from 'vuetify/iconsets/mdi'
import { zhHans } from 'vuetify/locale'

// Custom theme definitions
const lightTheme: ThemeDefinition = {
  dark: false,
  colors: {
    background: '#FFFFFF',
    surface: '#FFFFFF',
    'surface-variant': '#F5F5F5',
    'on-surface-variant': '#424242',
    primary: '#1976D2',
    'primary-darken-1': '#1565C0',
    secondary: '#424242',
    'secondary-darken-1': '#212121',
    error: '#FF5252',
    info: '#2196F3',
    success: '#4CAF50',
    warning: '#FB8C00',
    'on-background': '#1C1B1F',
    'on-surface': '#1C1B1F',
    'on-primary': '#FFFFFF',
    'on-secondary': '#FFFFFF',
    'on-error': '#FFFFFF',
    'on-info': '#FFFFFF',
    'on-success': '#FFFFFF',
    'on-warning': '#FFFFFF'
  }
}

const darkTheme: ThemeDefinition = {
  dark: true,
  colors: {
    background: '#121212',
    surface: '#1E1E1E',
    'surface-variant': '#2A2A2A',
    'on-surface-variant': '#FFFFFF',
    primary: '#2196F3',
    'primary-darken-1': '#1976D2',
    secondary: '#616161',
    'secondary-darken-1': '#424242',
    error: '#FF5252',
    info: '#2196F3',
    success: '#4CAF50',
    warning: '#FB8C00',
    'on-background': '#FFFFFF',
    'on-surface': '#FFFFFF',
    'on-primary': '#000000',
    'on-secondary': '#FFFFFF',
    'on-error': '#FFFFFF',
    'on-info': '#FFFFFF',
    'on-success': '#FFFFFF',
    'on-warning': '#000000'
  }
}

// Create Vuetify instance
export default createVuetify({
  components,
  directives,

  // Internationalization
  locale: {
    locale: 'zhHans',
    fallback: 'en',
    messages: { zhHans }
  },

  // Icons configuration
  icons: {
    defaultSet: 'mdi',
    aliases,
    sets: {
      mdi
    }
  },

  // Theme configuration
  theme: {
    defaultTheme: 'light',
    themes: {
      light: lightTheme,
      dark: darkTheme
    },
    variations: {
      colors: ['primary', 'secondary', 'accent'],
      lighten: 5,
      darken: 5
    }
  },

  // Display configuration
  display: {
    mobileBreakpoint: 'sm',
    thresholds: {
      xs: 0,
      sm: 600,
      md: 960,
      lg: 1280,
      xl: 1920
    }
  },

  // Default component props
  defaults: {
    global: {
      ripple: true
    },
    VAppBar: {
      flat: true,
      color: 'primary'
    },
    VBtn: {
      elevation: 2,
      rounded: 'lg',
      variant: 'elevated'
    },
    VCard: {
      elevation: 2,
      rounded: 'lg',
      variant: 'elevated'
    },
    VChip: {
      rounded: 'lg'
    },
    VTextField: {
      variant: 'outlined',
      density: 'comfortable',
      hideDetails: 'auto'
    },
    VTextarea: {
      variant: 'outlined',
      density: 'comfortable',
      hideDetails: 'auto'
    },
    VSelect: {
      variant: 'outlined',
      density: 'comfortable',
      hideDetails: 'auto'
    },
    VAutocomplete: {
      variant: 'outlined',
      density: 'comfortable',
      hideDetails: 'auto'
    },
    VCombobox: {
      variant: 'outlined',
      density: 'comfortable',
      hideDetails: 'auto'
    },
    VCheckbox: {
      density: 'comfortable',
      hideDetails: 'auto'
    },
    VRadioGroup: {
      density: 'comfortable',
      hideDetails: 'auto'
    },
    VSwitch: {
      density: 'comfortable',
      hideDetails: 'auto'
    },
    VSlider: {
      density: 'comfortable',
      hideDetails: 'auto'
    },
    VRangeSlider: {
      density: 'comfortable',
      hideDetails: 'auto'
    },
    VPagination: {
      density: 'comfortable',
      rounded: 'lg'
    },
    VTabs: {
      density: 'comfortable'
    },
    VTab: {
      rounded: 'lg'
    },
    VBreadcrumbs: {
      density: 'comfortable'
    },
    VList: {
      density: 'comfortable'
    },
    VListItem: {
      density: 'comfortable',
      rounded: 'lg'
    },
    VMenu: {
      rounded: 'lg'
    },
    VTooltip: {
      location: 'top'
    },
    VDialog: {
      rounded: 'lg'
    },
    VSnackbar: {
      rounded: 'lg'
    },
    VProgressCircular: {
      size: 40,
      width: 4
    },
    VProgressLinear: {
      height: 4,
      rounded: true
    },
    VDataTable: {
      density: 'comfortable',
      hover: true
    },
    VExpansionPanels: {
      variant: 'accordion',
      rounded: 'lg'
    },
    VExpansionPanel: {
      elevation: 2
    }
  },

  // Component aliases for easier usage
  aliases: {
    VBtnPrimary: components.VBtn,
    VBtnSecondary: components.VBtn,
    VCardFlat: components.VCard,
    VTextFieldOutlined: components.VTextField
  }
})