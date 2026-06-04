/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./src/**/*.{js,jsx,ts,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        background: '#0f172a',
        card: '#1e293b',
        border: '#334155',
        primary: '#ec4899',
        secondary: '#8b5cf6',
        'text-primary': '#ffffff',
        'text-secondary': '#94a3b8',
      },
    },
  },
  plugins: [],
}

