# FreshStart — Frontend

Static snapshot of the FreshStart landing page, originally designed in Readdy
(https://readdy.cc/preview/66575054-784b-4873-8550-6b0bdd554c90/16357634/).

## Run it locally

Open `index.html` in a browser, or serve the folder:

```bash
cd frontend
python3 -m http.server 8000   # then visit http://localhost:8000
```

## Structure

```
frontend/
├── index.html            # Home page (all content lives here)
└── assets/
    ├── css/
    │   ├── main.css           # Site styles (compiled Tailwind from Readdy)
    │   ├── fontawesome.min.css
    │   └── remixicon.min.css
    ├── fonts/            # Google Fonts stylesheets (load fonts from fonts.gstatic.com)
    └── images/           # hero-campus, pre-resumption, campus-navigation, about-freshstart
```

## Known limitations (things to polish)

- **Only the Home page is here.** The About, Guides (`/services`) and Contact
  nav links still point to the Readdy preview, because those pages were never
  exported.
- **No JavaScript.** The original Readdy React bundle was removed: its router is
  hard-coded to Readdy's preview URL, so it blanked the page when served
  anywhere else. As a result the mobile menu button and the forms (contact,
  newsletter) are not wired up yet. The FAQ accordion still works, because it
  uses native `<details>`.
- The forms are not connected to the backend (`../backend`) yet.
- The favicon is still the Readdy logo, and the phone number `(512) 555-0142` is placeholder content.
