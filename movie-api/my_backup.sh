#!/bin/bash

#######################################
# Automated Backup System using RSYNC
# Usage: ./my_backup.sh <source_dir> <dest_dir>
# Example: ./my_backup.sh ~/documents ~/backups
#
# Features:
# - Validates input directories
# - Creates timestamped backups
# - Logs all operations
# - Handles errors gracefully
# - Excludes temporary files
#######################################

# Configuration
LOG_FILE="$HOME/backup.log"
TIMESTAMP=$(date "+%Y%m%d_%H%M%S")

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

#######################################
# Log message to file and console
# Arguments:
#   $1 - Log level (INFO, ERROR, WARNING)
#   $2 - Message
# Outputs:
#   Writes to LOG_FILE and stdout
#######################################
log_message() {
    local level=$1
    shift
    local message="$@"
    local timestamp=$(date "+%Y-%m-%d %H:%M:%S")

    # Write to log file
    echo "[$timestamp] [$level] $message" >> "$LOG_FILE"

    # Display on console with colors
    case $level in
        "ERROR")
            echo -e "${RED}[ERROR]${NC} $message"
            ;;
        "WARNING")
            echo -e "${YELLOW}[WARNING]${NC} $message"
            ;;
        "INFO")
            echo -e "${GREEN}[INFO]${NC} $message"
            ;;
        "DEBUG")
            echo -e "${BLUE}[DEBUG]${NC} $message"
            ;;
        *)
            echo "[$level] $message"
            ;;
    esac
}

#######################################
# Validate if directory exists and is readable
# Arguments:
#   $1 - Directory path
# Returns:
#   0 if valid, 1 if invalid
#######################################
validate_directory() {
    local dir=$1

    if [ -z "$dir" ]; then
        log_message "ERROR" "Directory path is empty"
        return 1
    fi

    if [ ! -d "$dir" ]; then
        log_message "ERROR" "Directory does not exist: $dir"
        return 1
    fi

    if [ ! -r "$dir" ]; then
        log_message "ERROR" "No read permission for directory: $dir"
        return 1
    fi

    return 0
}

#######################################
# Perform backup using RSYNC
# Arguments:
#   $1 - Source directory
#   $2 - Destination directory
# Returns:
#   0 if successful, 1 if failed
#######################################
perform_backup() {
    local source=$1
    local dest=$2
    local backup_dir="${dest}/backup_${TIMESTAMP}"

    log_message "INFO" "Starting backup from $source to $backup_dir"

    # Create destination directory
    mkdir -p "$backup_dir"

    if [ $? -ne 0 ]; then
        log_message "ERROR" "Failed to create backup directory: $backup_dir"
        return 1
    fi

    log_message "INFO" "Backup directory created: $backup_dir"

    # Perform RSYNC with options
    log_message "INFO" "Executing RSYNC..."

    rsync -avz --stats \
    --exclude='*.tmp' \
    --exclude='*.swp' \
    --exclude='cache/' \
    --exclude='*.cache' \
    --exclude='node_modules/' \
    --exclude='__pycache__/' \
    "$source/" "$backup_dir/" 2>&1 | tee -a "$LOG_FILE"
    # Check RSYNC exit status
    if [ ${PIPESTATUS[0]} -eq 0 ]; then
        log_message "INFO" "Backup completed successfully"
        return 0
    else
        log_message "ERROR" "Backup failed (RSYNC returned error)"
        return 1
    fi
}

#######################################
# Display usage information
#######################################
show_usage() {
    cat << EOF
Usage: $0 <source_directory> <destination_directory>

Description:
  Creates a timestamped backup of source directory to destination using RSYNC.

Arguments:
  source_directory      Directory to backup
  destination_directory Location to store backup

Example:
  $0 ~/documents ~/backups

  This will create: ~/backups/backup_YYYYMMDD_HHMMSS/

Features:
  - Incremental backup using RSYNC
  - Timestamps for backup tracking
  - Automatic logging to ~/backup.log
  - Excludes temporary files (*.tmp, .cache/, node_modules/)
  - Colored console output
  - Error handling

Exit Codes:
  0 - Success
  1 - Error occurred

EOF
}

#######################################
# Main script execution
#######################################
main() {
    echo "========================================"
    echo "     Automated Backup System v1.0"
    echo "========================================"
    echo ""

    # Check number of arguments
    if [ $# -ne 2 ]; then
        log_message "ERROR" "Invalid number of arguments (expected 2, got $#)"
        echo ""
        show_usage
        exit 1
    fi

    SOURCE_DIR="$1"
    DEST_DIR="$2"

    # Display configuration
    log_message "INFO" "Configuration:"
    log_message "INFO" "  Source: $SOURCE_DIR"
    log_message "INFO" "  Destination: $DEST_DIR"
    log_message "INFO" "  Log file: $LOG_FILE"
    log_message "INFO" "  Timestamp: $TIMESTAMP"
    echo ""

    # Validate source directory
    log_message "INFO" "Validating source directory..."
    if ! validate_directory "$SOURCE_DIR"; then
        exit 1
    fi
    log_message "INFO" "Source directory validated: $SOURCE_DIR"
    echo ""

    # Check or create destination directory
    log_message "INFO" "Checking destination directory..."
    if [ ! -d "$DEST_DIR" ]; then
        log_message "WARNING" "Destination directory does not exist"
        log_message "INFO" "Creating destination directory: $DEST_DIR"

        mkdir -p "$DEST_DIR"

        if [ $? -ne 0 ]; then
            log_message "ERROR" "Failed to create destination directory"
            exit 1
        fi

        log_message "INFO" "Destination directory created"
    else
        log_message "INFO" "Destination directory exists: $DEST_DIR"
    fi
    echo ""

    # Perform backup
    if perform_backup "$SOURCE_DIR" "$DEST_DIR"; then
        echo ""
        echo "========================================"
        echo "         Backup Summary"
        echo "========================================"
        echo -e "${GREEN}Status:${NC}      SUCCESS ✓"
        echo "Source:      $SOURCE_DIR"
        echo "Destination: ${DEST_DIR}/backup_${TIMESTAMP}/"
        echo "Log file:    $LOG_FILE"
        echo "Timestamp:   $TIMESTAMP"
        echo "========================================"

        # Show disk usage of backup
        echo ""
        log_message "INFO" "Backup size:"
        du -sh "${DEST_DIR}/backup_${TIMESTAMP}/"

        exit 0
    else
        echo ""
        echo "========================================"
        echo "         Backup Summary"
        echo "========================================"
        echo -e "${RED}Status:${NC}      FAILED ✗"
        echo "Check log:   $LOG_FILE"
        echo "========================================"

        exit 1
    fi
}

# Execute main function with all script arguments
main "$@"
