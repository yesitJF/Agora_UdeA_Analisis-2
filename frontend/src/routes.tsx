import { createBrowserRouter } from "react-router"
import { ProtectedLayout } from "./components/ProtectedLayout"
import { CommunitiesPage } from "./pages/CommunitiesPage"
import { HomePage } from "./pages/HomePage"
import { LoginPage } from "./pages/LoginPage"
import { MaterialsPage } from "./pages/MaterialsPage"
import { NewCommunityPage } from "./pages/NewCommunityPage"
import { NewMaterialPage } from "./pages/NewMaterialPage"
import { NewPublicationPage } from "./pages/NewPublicationPage"
import { NotFoundPage } from "./pages/NotFoundPage"
import { ProfilePage } from "./pages/ProfilePage"
import { PublicationDetailPage } from "./pages/PublicationDetailPage"
import { RegisterPage } from "./pages/RegisterPage"

export const router = createBrowserRouter([
  { path: "/login", Component: LoginPage },
  { path: "/registro", Component: RegisterPage },
  {
    Component: ProtectedLayout,
    children: [
      { path: "/", Component: HomePage },
      { path: "/publicaciones/nueva", Component: NewPublicationPage },
      { path: "/publicaciones/:id", Component: PublicationDetailPage },
      { path: "/material", Component: MaterialsPage },
      { path: "/material/nuevo", Component: NewMaterialPage },
      { path: "/comunidades", Component: CommunitiesPage },
      { path: "/comunidades/nueva", Component: NewCommunityPage },
      { path: "/perfil", Component: ProfilePage },
    ],
  },
  { path: "*", Component: NotFoundPage },
])
