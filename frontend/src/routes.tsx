import { createBrowserRouter } from "react-router"
import { ProtectedLayout } from "./components/ProtectedLayout"
import { AdminPage } from "./pages/AdminPage"
import { CommunitiesPage } from "./pages/CommunitiesPage"
import { HomePage } from "./pages/HomePage"
import { LoginPage } from "./pages/LoginPage"
import { MaterialDetailPage } from "./pages/MaterialDetailPage"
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
      { path: "/anuncios", element: <HomePage key="anuncios" seccion="Anuncio" /> },
      { path: "/proyectos", element: <HomePage key="proyectos" seccion="Proyecto" /> },
      { path: "/ofertas", element: <HomePage key="ofertas" seccion="Producto o servicio" /> },
      { path: "/material", Component: MaterialsPage },
      { path: "/material/:id", Component: MaterialDetailPage },
      { path: "/material/nuevo", Component: NewMaterialPage },
      { path: "/comunidades", Component: CommunitiesPage },
      { path: "/comunidades/nueva", Component: NewCommunityPage },
      { path: "/admin", Component: AdminPage },
      { path: "/perfil", Component: ProfilePage },
    ],
  },
  { path: "*", Component: NotFoundPage },
])
