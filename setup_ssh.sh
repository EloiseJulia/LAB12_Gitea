#!/bin/bash

# SSH Setup Script for Gitea
# This script helps configure SSH keys for Gitea access

set -e  # Exit on any error

echo "=== Gitea SSH Configuration ==="

# Check if SSH key already exists
if [ ! -f ~/.ssh/id_ed25519 ] && [ ! -f ~/.ssh/id_rsa ]; then
    echo "No SSH key found. Generating new Ed25519 key..."
    ssh-keygen -t ed25519 -C "gitea-$(hostname)" -f ~/.ssh/id_ed25519 -N ""
    echo "SSH key generated successfully."
else
    echo "Existing SSH key found."
fi

# Display public key
echo ""
echo "=== Your SSH Public Key ==="
if [ -f ~/.ssh/id_ed25519.pub ]; then
    cat ~/.ssh/id_ed25519.pub
elif [ -f ~/.ssh/id_rsa.pub ]; then
    cat ~/.ssh/id_rsa.pub
else
    echo "Error: No public key found."
    exit 1
fi

echo ""
echo "=== Instructions ==="
echo "1. Copy the public key above"
echo "2. Go to http://localhost:3000"
echo "3. Login to Gitea"
echo "4. Click your avatar → Settings → SSH/GPG Keys"
echo "5. Click 'Add Key', paste the key, and save"
echo "6. Test with: ssh -T git@localhost -p 2222"
