import { Route, Routes } from 'react-router'
import { AppLayout } from './components/layout/AppLayout'

import {
  HomePage,
  EquipmentPage,
  HowItWorksPage,
  LoginPage,
  RegisterPage,
  ListEquipmentPage,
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