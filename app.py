"""
Simple Flask application for Docker Compose Lab
This is a pre-written application - students focus on Docker Compose, not Flask code
"""
from flask import Flask, jsonify, request
import psycopg2
import os

app = Flask(__name__)

def get_db_connection():
    """Connect to PostgreSQL database"""
    return psycopg2.connect(os.getenv('DATABASE_URL'))

@app.route('/')
def home():
    return jsonify({
        'message': 'Flask + Docker Compose Lab',
        'status': 'running'
    })

@app.route('/health')
def health():
    """Health check endpoint - tests database connection"""
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute('SELECT version()')
        db_version = cur.fetchone()[0]
        cur.close()
        conn.close()
        return jsonify({
            'status': 'healthy',
            'database': 'connected',
            'db_version': db_version.split(',')[0]  # Shortened version
        })
    except Exception as e:
        return jsonify({
            'status': 'unhealthy',
            'error': str(e)
        }), 500

@app.route('/users', methods=['GET'])
def get_users():
    """Get all users from database"""
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        
        # Create table if it doesn't exist
        cur.execute('''
            CREATE TABLE IF NOT EXISTS users (
                id SERIAL PRIMARY KEY,
                username VARCHAR(80) UNIQUE NOT NULL,
                email VARCHAR(120) UNIQUE NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        ''')
        
        # Get all users
        cur.execute('SELECT id, username, email, created_at FROM users')
        users = cur.fetchall()
        
        conn.commit()
        cur.close()
        conn.close()
        
        return jsonify([{
            'id': user[0],
            'username': user[1],
            'email': user[2],
            'created_at': user[3].isoformat()
        } for user in users])
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500

@app.route('/users', methods=['POST'])
def create_user():
    """Create a new user"""
    try:
        data = request.get_json()
        username = data.get('username')
        email = data.get('email')
        
        if not username or not email:
            return jsonify({'error': 'username and email required'}), 400
        
        conn = get_db_connection()
        cur = conn.cursor()
        
        # Create table if it doesn't exist
        cur.execute('''
            CREATE TABLE IF NOT EXISTS users (
                id SERIAL PRIMARY KEY,
                username VARCHAR(80) UNIQUE NOT NULL,
                email VARCHAR(120) UNIQUE NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        ''')
        
        # Insert user
        cur.execute(
            'INSERT INTO users (username, email) VALUES (%s, %s) RETURNING id, created_at',
            (username, email)
        )
        user_id, created_at = cur.fetchone()
        
        conn.commit()
        cur.close()
        conn.close()
        
        return jsonify({
            'id': user_id,
            'username': username,
            'email': email,
            'created_at': created_at.isoformat()
        }), 201
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500

if __name__ == '__main__':
    # This is for local testing only
    # In Docker, we'll use python app.py directly
    app.run(host='0.0.0.0', port=5000, debug=False)
