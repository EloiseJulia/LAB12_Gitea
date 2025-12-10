const { createApp } = Vue

createApp({
    data() {
        return {
            movies: [],
            loading: true,
            showLoginModal: false,
            showAddModal: false,
        
            user: null,
            
            loginForm: { username: '', password: '' },
            newMovie: { title: '', director: '', releaseYear: 2025, genre: '' },
            
            apiUrl: 'http://localhost:8080/api'
        }
    },
    computed: {
        isAdmin() {
            return this.user && this.user.username === 'admin';
        },
        isUser() {
            return this.user && this.user.username !== 'admin';
        },
        userRole() {
            if (!this.user) return 'Guest';
            return this.isAdmin ? 'Admin' : 'User';
        }
    },
    methods: {
        getHeaders() {
            const headers = { 'Content-Type': 'application/json' };
            if (this.user && this.user.token) {
                headers['Authorization'] = `Bearer ${this.user.token}`;
            }
            return headers;
        },

        async fetchMovies() {
            this.loading = true;
            try {
                const res = await fetch(`${this.apiUrl}/movies`);
                if (!res.ok) throw new Error("Failed to load");
                const data = await res.json();
                this.movies = data.map(m => ({...m, tempRating: ''})); 
            } catch (err) {
                console.error(err);
            } finally {
                this.loading = false;
            }
        },

        async handleLogin() {
            try {
                const res = await fetch(`${this.apiUrl}/auth/login`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(this.loginForm)
                });

                if (!res.ok) throw new Error("Login failed");
                
                const data = await res.json();
                const token = data.token || data.accessToken;

                this.user = {
                    username: this.loginForm.username,
                    token: token
                };
                
                localStorage.setItem('movieUser', JSON.stringify(this.user));
                
                this.showLoginModal = false;
                this.loginForm = { username: '', password: '' };
                alert(`Welcome back, ${this.user.username}!`);
                
            } catch (err) {
                alert("Login failed! Check your username/password.");
            }
        },

        logout() {
            this.user = null;
            localStorage.removeItem('movieUser');
            window.location.reload();
        },

        async handleAddMovie() {
            try {
                const res = await fetch(`${this.apiUrl}/movies`, {
                    method: 'POST',
                    headers: this.getHeaders(),
                    body: JSON.stringify(this.newMovie)
                });
                
                if (!res.ok) {
                    if (res.status === 403) throw new Error("Access Denied: Admins only!");
                    throw new Error("Failed to add movie");
                }

                alert("Movie added successfully!");
                this.showAddModal = false;
                this.newMovie = { title: '', director: '', releaseYear: 2025, genre: '' };
                this.fetchMovies();
            } catch (err) {
                alert(err.message);
            }
        },

        async deleteMovie(id) {
            if (!confirm("Are you sure you want to delete this movie?")) return;
            try {
                const res = await fetch(`${this.apiUrl}/movies/${id}`, {
                    method: 'DELETE',
                    headers: this.getHeaders()
                });
                if (!res.ok) throw new Error("Delete failed");
                this.fetchMovies();
            } catch (err) {
                alert(err.message);
            }
        },

        async submitRating(movie) {
            if (!movie.tempRating) return alert("Please select a star rating");
            
            try {
                const res = await fetch(`${this.apiUrl}/ratings`, {
                    method: 'POST',
                    headers: this.getHeaders(),
                    body: JSON.stringify({ 
                        movieId: movie.id, 
                        stars: parseInt(movie.tempRating),
                        comment: "User rating from frontend",
                        userName: this.user ? this.user.username : "Anonymous"
                    })
                });

                if (!res.ok) throw new Error("Failed to rate");
                
                alert("Rating submitted!");
                this.fetchMovies();
            } catch (err) {
                alert(err.message);
            }
        }
    },
    mounted() {
        const savedUser = localStorage.getItem('movieUser');
        if (savedUser) {
            this.user = JSON.parse(savedUser);
        }
        this.fetchMovies();
    }
}).mount('#app')