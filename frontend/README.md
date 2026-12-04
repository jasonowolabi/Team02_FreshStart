# FreshStart — Frontend

A multi-page website (plain HTML, CSS and JavaScript, no build step) that talks to
the Spring Boot backend in `../backend`. The design comes from the original Readdy
prototype.

## Run it locally

You need **two things running**: the backend and a small web server for the frontend.

**1. Start the backend** (Java 21 + Maven):

```bash
cd backend
mvn spring-boot:run          # API on http://localhost:8080/api/v1
```

**2. Serve the frontend**, using either option:

- **VS Code:** install the *Live Server* extension, open `frontend/index.html`,
  then click **Go Live** (it opens on port 5500).
- **Terminal:**
  ```bash
  cd frontend
  python3 -m http.server 8000    # then visit http://localhost:8000
  ```

> Double-clicking `index.html` shows the pages, but the browser blocks calls to the
> backend from a `file://` page, so login, checklists and search won't work that way.
> The backend only accepts the addresses listed under `app.cors.allowed-origins` in
> `backend/src/main/resources/application.yml` (ports 3000, 5173, 5500 and 8000 on localhost).

### Test accounts (created automatically by the backend)

| Role    | Email                          | Password      |
|---------|--------------------------------|---------------|
| Student | `amina.okafor@student.edu.ng`  | `Student123!` |
| Admin   | `admin@freshstart.edu.ng`      | `Admin123!`   |

The backend uses an in-memory database, so new accounts and checklist changes are
lost when it restarts.

## Pages

| Page              | File              | Backend endpoint(s)                                   | Login needed |
|-------------------|-------------------|-------------------------------------------------------|--------------|
| Home              | `index.html`      | `GET /faqs` (FAQ section)                             | No           |
| My Checklist      | `checklist.html`  | `/checklists/**`, `GET /onboarding-guides`            | Student      |
| Campus Map        | `campus.html`     | `GET /locations?buildingType=&query=`                 | No           |
| Academics         | `academics.html`  | `GET /academic-guides?guideType=&query=`              | No           |
| Student Services  | `services.html`   | `GET /services?query=`                                | No           |
| FAQs              | `faqs.html`       | `GET /faqs?categoryId=&query=`, `GET /categories`     | No           |
| Log in            | `login.html`      | `POST /auth/login`                                    | —            |
| Create account    | `register.html`   | `POST /auth/register`                                 | —            |

After logging in, the token from the backend is kept in the browser's
`localStorage` and sent with every request. It expires after 24 hours, and the
user is then sent back to the login page.

## Structure

```
frontend/
├── *.html                  # One file per page (see table above)
└── assets/
    ├── css/
    │   ├── main.css        # Original Readdy design (compiled Tailwind, don't edit)
    │   └── app.css         # Styles for the new pages and components, edit this one
    ├── js/
    │   ├── config.js       # Backend address. Change it here if the API moves.
    │   ├── api.js          # fetch() wrapper, login session, error messages, helpers
    │   ├── layout.js       # Shared header, menu and footer. Edit navigation here.
    │   ├── motion.js       # Scroll reveals, header shadow, count-up, toasts
    │   ├── listing.js      # Reusable search + filter + pagination list
    │   └── pages/          # One script per page
    ├── fonts/              # Google Fonts stylesheets
    └── images/
```

**Adding a page:** copy one of the existing pages (e.g. `services.html`), change the
title and content, create its script in `assets/js/pages/`, then add a link to
`NAV_LINKS` in `assets/js/layout.js`.

## Motion and accessibility

- Motion settings live at the top of the "Motion system" section in `app.css`:
  one easing curve (`--fs-ease`) and three durations (`--fs-fast` 150ms for hover and
  press, `--fs-base` 240ms for menus and toggles, `--fs-slow` 560ms for content entering).
  Only `opacity` and `transform` are animated, so it stays smooth on low-end phones.
- Sections fade up as they scroll into view: `[data-reveal]` on the home page and
  `.fs-reveal` anywhere else (driven by `motion.js`).
- If a visitor has *reduce motion* turned on in their device settings, every
  animation is switched off and content simply appears.
- All pages pass an automated accessibility audit (axe-core, WCAG 2.1 AA) with no
  violations. Buttons and links are at least 44px tall on phones.

**`main.css` caveat:** it only contains the Tailwind classes the original home page
used, so a Tailwind class you add yourself (e.g. `lg:grid-cols-4`) may do nothing.
Put new styles in `app.css` instead.

## Not connected yet

- **Contact form and newsletter sign-up** on the home page: the backend has no
  endpoints for them yet, so submitting shows a note pointing to the FAQs and
  Student Services rather than pretending the message was sent.
- **Admin pages:** the backend has `/api/v1/admin/**` endpoints for managing content,
  but there is no admin screen yet. Admins can log in, but they land on the home page.
- The phone number `(512) 555-0142` and the testimonials on the home page are
  placeholder content from the prototype.
