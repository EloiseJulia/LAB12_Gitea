# Movie Rating Frontend 🎬

A Vue.js 3 frontend application for the Movie Rating API.

## 🚀 Quick Start

### Development

```bash
# Install dependencies
npm install

# Start dev server
npm run dev
```

The app will be available at http://localhost:3000

### Production Build

```bash
npm run build
```

### Docker

```bash
docker build -t movie-frontend .
docker run -p 3000:80 movie-frontend
```

## 📁 Project Structure

```
movie-frontend/
├── src/
│   ├── components/      # Reusable components
│   ├── views/           # Page components
│   │   ├── HomeView.vue
│   │   ├── MovieDetailView.vue
│   │   ├── LoginView.vue
│   │   └── RegisterView.vue
│   ├── services/        # API services
│   │   └── api.js
│   ├── styles/          # Global styles
│   │   └── main.css
│   ├── App.vue          # Root component
│   └── main.js          # Entry point
├── public/
├── Dockerfile
├── nginx.conf
├── package.json
└── vite.config.js
```

## ✨ Features

- Browse all movies
- View movie details and ratings
- User registration and login
- Submit ratings (authenticated users)
- Responsive dark theme design

## 🛠️ Tech Stack

- Vue.js 3
- Vue Router
- Axios
- Vite
- Nginx (production)

