import { test, expect, type Page } from "@playwright/test"
import { randomUUID } from "node:crypto"
import { readFile } from "node:fs/promises"
import { join } from "node:path"

const alumno = process.env.QA_ALUMNO!
const admin = process.env.QA_ADMIN!
const clave = process.env.QA_CLAVE!
const archivo = (nombre: string) => join(process.env.QA_ARCHIVOS!, nombre)
const tarjeta = (page: Page, titulo: string) => page.locator("article").filter({ has: page.getByRole("heading", { name: titulo, exact: true }) })

async function ingresar(page: Page, correo = alumno) {
  await page.goto("/login")
  await page.getByLabel("Correo institucional").fill(correo)
  await page.getByLabel("Contraseña", { exact: true }).fill(clave)
  await page.getByRole("button", { name: "Iniciar sesión" }).click()
  await expect(page).toHaveURL(/\/$/)
}

async function cambiarCuenta(page: Page, correo: string) {
  await page.getByRole("button", { name: "Cerrar sesión" }).click()
  await expect(page).toHaveURL(/\/login$/)
  await ingresar(page, correo)
}

async function prepararPublicacion(page: Page, categoria: string, titulo: string) {
  await page.goto("/publicaciones/nueva")
  await page.locator("#categoria").selectOption(categoria)
  await page.locator("#titulo").fill(titulo)
  await page.locator("#contenido").fill("Contenido de prueba")
}

async function publicar(page: Page, titulo: string) {
  await page.getByRole("button", { name: "Publicar", exact: true }).click()
  await expect(tarjeta(page, titulo)).toBeVisible()
}

test.afterEach(async ({ page }, info) => {
  if (info.status === "passed") {
    await info.attach("Resultado visible", { body: await page.screenshot(), contentType: "image/png" })
  }
})

test("1.1 Registro institucional y primer inicio de sesión", async ({ page }) => {
  const correo = "qa." + randomUUID() + "@udea.edu.co"
  await page.goto("/registro")
  await page.locator("#nombreCompleto").fill("Cuenta de prueba")
  await page.locator("#correo").fill(correo)
  await page.locator("#programaId").selectOption("1")
  await page.locator("#contrasena").fill(clave)
  await page.getByRole("button", { name: "Crear cuenta" }).click()
  await expect(page.getByText("Tu cuenta fue creada. Ya puedes iniciar sesión.")).toBeVisible()
  await ingresar(page, correo)
  await expect(page.getByRole("button", { name: "Cerrar sesión" })).toBeVisible()
})

test("1.2 Edición de perfil con foto e intereses", async ({ page }) => {
  await ingresar(page)
  await page.goto("/perfil")
  await page.getByRole("button", { name: "Editar perfil" }).click()
  await page.locator("#semestre").fill("5")
  await page.locator("#descripcion").fill("Descripción de prueba")
  await page.locator("#intereses").fill("IA, datos")
  await page.locator("#foto").setInputFiles(archivo("perfil.png"))
  await page.getByRole("button", { name: "Guardar cambios" }).click()
  await expect(page.getByText("Tu perfil se actualizó correctamente.")).toBeVisible()
  await page.reload()
  await expect(page.getByText(/Semestre 5/)).toBeVisible()
  await expect(page.getByText("Descripción de prueba")).toBeVisible()
  for (const interes of ["IA", "datos"]) {
    await expect(page.locator(".intereses").getByText(interes, { exact: true })).toBeVisible()
  }
  await expect.poll(() => page.locator("img.foto-perfil").evaluate((img: HTMLImageElement) => img.naturalWidth)).toBeGreaterThan(0)
})

test("2.1 Creación de publicación clasificada", async ({ page }) => {
  await ingresar(page)
  const titulo = "Taller académico QA"
  await prepararPublicacion(page, "Académico", titulo)
  await publicar(page, titulo)
  await expect(page.locator("article").first()).toContainText(titulo)
  await expect(tarjeta(page, titulo).locator(".categoria")).toHaveText("Académico")
  await page.getByRole("button", { name: "Académico", exact: true }).click()
  await expect(tarjeta(page, titulo)).toBeVisible()
})

test("2.2 Búsqueda de ALGEBRA en menos de tres segundos", async ({ page }) => {
  await ingresar(page)
  await expect(tarjeta(page, "Contenido para moderación")).toBeVisible()
  await page.getByRole("searchbox").fill("ALGEBRA")
  const respuesta = page.waitForResponse(r => r.url().includes("/api/publicaciones?") &&
      new URL(r.url()).searchParams.get("q") === "ALGEBRA" && r.status() === 200)
  const inicio = Date.now()
  await page.getByRole("button", { name: "Buscar", exact: true }).click()
  await respuesta
  await expect(tarjeta(page, "Taller de álgebra para estudiantes")).toBeVisible()
  await expect(tarjeta(page, "Contenido para moderación")).toHaveCount(0)
  expect(Date.now() - inicio).toBeLessThan(3000)
})

test("2.3 Comentarios en orden y contador de respuestas", async ({ page }) => {
  await ingresar(page)
  await page.goto("/publicaciones/" + process.env.QA_CONVERSACION)
  for (const texto of ["Primera respuesta QA", "Segunda respuesta QA"]) {
    await page.locator("#comentario").fill(texto)
    await page.getByRole("button", { name: "Comentar" }).click()
    await expect(page.locator("article.comentario").last()).toContainText(texto)
  }
  await expect(page.locator("article.comentario").first()).toContainText("Primera respuesta QA")
  await expect(page.locator("article.comentario").first()).toContainText("Estudiante de prueba")
  await expect(page.locator("article.comentario time").first()).toHaveText(/\d/)
  await page.goto("/")
  await expect(tarjeta(page, "Taller de álgebra para estudiantes")).toContainText("2 comentarios")
})

test("3.1 Carga de PDF asociado a una asignatura", async ({ page }) => {
  await ingresar(page)
  await page.goto("/material/nuevo")
  await page.locator("#titulo").fill("Apuntes para el catálogo QA")
  await page.locator("#descripcion").fill("Contenido del material")
  await page.locator("#programaId").selectOption("1")
  await page.locator("#asignaturaId").selectOption("1")
  await page.locator("input[type=file]").setInputFiles(archivo("guia.pdf"))
  await page.getByRole("button", { name: "Publicar material", exact: true }).click()
  await expect(tarjeta(page, "Apuntes para el catálogo QA")).toContainText("Álgebra QA")
})

test("3.2 Filtrado y descarga íntegra del archivo original", async ({ page }) => {
  await ingresar(page)
  await page.goto("/material")
  await expect(tarjeta(page, "Historia alternativa QA")).toBeVisible()
  await page.locator("#asignatura-filtro").selectOption("1")
  await expect(tarjeta(page, "Historia alternativa QA")).toHaveCount(0)
  const descarga = page.waitForEvent("download")
  await tarjeta(page, "Guía original QA").getByRole("button", { name: "Descargar" }).click()
  const resultado = await descarga
  expect(resultado.suggestedFilename()).toBe("guia.pdf")
  expect(await readFile((await resultado.path())!)).toEqual(await readFile(archivo("guia.pdf")))
})

test("4.1 Creación de comunidad y unión de otro estudiante", async ({ page }) => {
  await ingresar(page, admin)
  await page.goto("/comunidades/nueva")
  const nombre = "Semillero de prueba"
  await page.locator("#nombre").fill(nombre)
  await page.locator("#tipo").selectOption("Interés")
  await page.locator("#descripcion").fill("Descripción de la comunidad")
  await page.getByRole("button", { name: "Crear comunidad" }).click()
  await expect(tarjeta(page, nombre)).toContainText("1 miembros")
  await expect(tarjeta(page, nombre).getByText("Miembro", { exact: true })).toBeVisible()
  await cambiarCuenta(page, alumno)
  await page.goto("/comunidades")
  await tarjeta(page, nombre).getByRole("button", { name: "Unirme" }).click()
  await expect(tarjeta(page, nombre)).toContainText("2 miembros")
  await expect(tarjeta(page, nombre).getByText("Miembro", { exact: true })).toBeVisible()
})

test("5.1 Anuncio futuro visible y anuncio vencido excluido", async ({ page }) => {
  await ingresar(page)
  await prepararPublicacion(page, "Anuncio", "Evento futuro QA")
  await page.getByRole("combobox", { name: "Tipo", exact: true }).selectOption("Evento")
  await page.getByLabel("Vigente hasta").fill("2099-01-01")
  await publicar(page, "Evento futuro QA")
  await expect(page).toHaveURL(/\/anuncios$/)
  await expect(tarjeta(page, "Evento anterior QA")).toHaveCount(0)
})

test("5.2 Metadatos y filtros de proyectos y ofertas", async ({ page }) => {
  await ingresar(page)
  await prepararPublicacion(page, "Proyecto", "Proyecto QA")
  await page.getByLabel("Área de conocimiento").selectOption("Ingeniería")
  await page.getByLabel("Estado").selectOption("Idea")
  await page.getByLabel("Perfiles o habilidades buscadas").fill("Diseño")
  await publicar(page, "Proyecto QA")
  await page.getByLabel("Área de conocimiento").selectOption("Salud")
  await expect(tarjeta(page, "Proyecto QA")).toHaveCount(0)
  await page.getByLabel("Área de conocimiento").selectOption("Ingeniería")
  await page.getByLabel("Estado").selectOption("Idea")
  await page.getByRole("link", { name: "Proyecto QA" }).click()
  await expect(page.getByText("Diseño", { exact: true })).toBeVisible()
  await prepararPublicacion(page, "Producto o servicio", "Servicio QA")
  await page.getByRole("combobox", { name: "Tipo", exact: true }).selectOption("Servicio")
  await page.getByLabel("Precio (COP)").fill("0")
  await page.getByLabel("Contacto o enlace").fill("Contacto QA")
  await publicar(page, "Servicio QA")
  await expect(page).toHaveURL(/\/ofertas$/)
  await expect(tarjeta(page, "Proyecto QA")).toHaveCount(0)
  await page.getByRole("link", { name: "Servicio QA" }).click()
  await expect(page.getByText("Contacto QA", { exact: true })).toBeVisible()
})

test("6.1 Reporte, resolución y consulta administrativa", async ({ page }) => {
  await ingresar(page)
  await page.goto("/publicaciones/" + process.env.QA_REPORTABLE)
  await page.getByText("Reportar publicación", { exact: true }).click()
  await page.getByLabel("Motivo").selectOption("Spam")
  await page.getByRole("button", { name: "Enviar reporte" }).click()
  await expect(page.getByText("Reporte enviado. Está pendiente de revisión.")).toBeVisible()
  await cambiarCuenta(page, admin)
  await page.goto("/admin")
  const reporte = tarjeta(page, "Contenido para moderación")
  await expect(reporte).toContainText("Spam")
  page.once("dialog", dialog => dialog.accept())
  await reporte.getByRole("button", { name: "Eliminar publicación" }).click()
  await expect(page.getByText("No hay reportes pendientes.")).toBeVisible()
  await page.goto("/")
  await expect(tarjeta(page, "Taller de álgebra para estudiantes")).toBeVisible()
  await expect(tarjeta(page, "Contenido para moderación")).toHaveCount(0)
  await page.goto("/admin")
  await page.getByRole("button", { name: "Usuarios" }).click()
  const cuenta = tarjeta(page, "Estudiante de prueba")
  await expect(cuenta).toContainText("Programa QA")
  await expect(cuenta).toContainText(/Registro.*\d.*ACTIVO/)
})
