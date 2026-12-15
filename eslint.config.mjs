import js from '@eslint/js'
import globals from 'globals'

export default [{
  files: ['src/main/webapp/resources/*.js'],
  rules: js.configs.recommended.rules,
  languageOptions: { globals: globals.browser }
}]
