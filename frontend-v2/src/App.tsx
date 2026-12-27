import { Route, Routes } from 'react-router'

import { AppLayout } from './components/layout/AppLayout'

import { LoginPage } from './pages/auth/LoginPage'

import { RegisterPage } from './pages/auth/RegisterPage'

import {
  HomePage,
  EquipmentPage,
  HowItWorksPage,
  ListEquipmentPage,
  ForgotPasswordPage,
  NotFoundPage,
} from './pages/PublicPages'

function App() {
  return (
    <Routes>
      <Route element={<AppLayout />}>

        <Route
          index
          element={<HomePage />}
        />

        <Route
          path="equipment"
          element={<EquipmentPage />}
        />

        <Route
          path="how-it-works"
          element={<HowItWorksPage />}
        />

        <Route
          path="login"
          element={<LoginPage />}
        />

        <Route
          path="register"
          element={<RegisterPage />}
        />

        <Route
          path="forgot-password"
          element={<ForgotPasswordPage />}
        />

        <Route
          path="list-equipment"
          element={<ListEquipmentPage />}
        />

        <Route
          path="*"
          element={<NotFoundPage />}
        />

      </Route>
    </Routes>
  )
}

export default App