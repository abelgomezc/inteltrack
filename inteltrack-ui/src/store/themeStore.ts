import { create } from 'zustand'
import { persist } from 'zustand/middleware'

type Theme = 'dark' | 'light'

interface ThemeState {
  theme: Theme
  toggleTheme: () => void
  setTheme: (theme: Theme) => void
}

export const useThemeStore = create<ThemeState>()(
  persist(
    (set, get) => ({
      theme: 'dark',
      toggleTheme: () => {
        const newTheme = get().theme === 'dark' ? 'light' : 'dark'
        set({ theme: newTheme })
        document.documentElement.classList.toggle('light', newTheme === 'light')
      },
      setTheme: (theme) => {
        set({ theme })
        document.documentElement.classList.toggle('light', theme === 'light')
      },
    }),
    {
      name: 'inteltrack-theme',
      onRehydrateStorage: () => (state) => {
        // Apply theme on page load
        if (state?.theme === 'light') {
          document.documentElement.classList.add('light')
        }
      },
    }
  )
)
