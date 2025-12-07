#!/usr/bin/env python3
"""
Roometrix Serial Number Generator & Validator
============================================

This script generates valid Serial Numbers from Device IDs and can also
validate if a given Device ID matches a Serial Number.

Algorithm:
----------
1. Device ID: 6-digit number (e.g., 123456)
2. Serial Number format: RM-XXXXXX-YYYY (12 chars total without dashes)
   - RM: Roometrix prefix
   - XXXXXX: Encoded Device ID (base36 with salt)
   - YYYY: Checksum (CRC-like verification)

The encoding uses a secret salt and base36 transformation to obfuscate
the Device ID while maintaining reversibility for validation.

Author: Paweł Ryfiak
"""

import hashlib
import sys

# Secret salt for encoding (should match Java implementation)
COMPANY_SALT = "ROOMETRIX2025"
ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"  # Base36


def encode_device_id(device_id: int) -> str:
    """
    Encode a 6-digit Device ID into a 6-character alphanumeric code.
    Uses XOR with salt-derived key and base36 encoding.
    """
    # Generate a numeric key from the salt
    salt_hash = hashlib.md5(COMPANY_SALT.encode()).hexdigest()
    key = int(salt_hash[:8], 16) % 1000000  # 6-digit key

    # XOR the device ID with the key
    encoded_num = device_id ^ key

    # Add an offset to ensure we always get 6 chars
    encoded_num = (encoded_num + 1000000) % 2176782336  # max value for 6 base36 chars

    # Convert to base36
    result = ""
    for _ in range(6):
        result = ALPHABET[encoded_num % 36] + result
        encoded_num //= 36

    return result


def decode_to_device_id(encoded: str) -> int:
    """
    Decode a 6-character code back to the original Device ID.
    """
    # Convert from base36 to number
    num = 0
    for char in encoded.upper():
        num = num * 36 + ALPHABET.index(char)

    # Remove offset
    num = (num - 1000000 + 2176782336) % 2176782336

    # Generate the same key from salt
    salt_hash = hashlib.md5(COMPANY_SALT.encode()).hexdigest()
    key = int(salt_hash[:8], 16) % 1000000

    # XOR to get original device ID
    return num ^ key


def generate_checksum(device_id: int, encoded_part: str) -> str:
    """
    Generate a 4-character checksum for validation.
    Uses SHA256 hash of device_id + encoded_part + salt.
    """
    data = f"{device_id}{encoded_part}{COMPANY_SALT}"
    hash_hex = hashlib.sha256(data.encode()).hexdigest()

    # Take 4 characters from hash, converted to uppercase alphanumeric
    checksum_num = int(hash_hex[:8], 16)

    result = ""
    for _ in range(4):
        result = ALPHABET[checksum_num % 36] + result
        checksum_num //= 36

    return result


def generate_serial_number(device_id: int) -> str:
    """
    Generate a complete Serial Number from a Device ID.

    Args:
        device_id: Device identifier (1-999999)

    Returns:
        Serial number in format: RM-XXXXXX-YYYY
    """
    if not 1 <= device_id <= 999999:
        raise ValueError("Device ID must be between 1 and 999999")

    encoded_part = encode_device_id(device_id)
    checksum = generate_checksum(device_id, encoded_part)

    return f"RM-{encoded_part}-{checksum}"


def validate_serial_number(device_id: int, serial_number: str) -> bool:
    """
    Validate if a Serial Number matches a Device ID.

    Args:
        device_id: 6-digit device identifier
        serial_number: Serial number to validate (format: RM-XXXXXX-YYYY)

    Returns:
        True if valid, False otherwise
    """
    try:
        # Remove dashes and check format
        serial_clean = serial_number.upper().replace("-", "").replace(" ", "")

        if len(serial_clean) != 12:
            return False

        if not serial_clean.startswith("RM"):
            return False

        encoded_part = serial_clean[2:8]
        provided_checksum = serial_clean[8:12]

        # Verify the encoded part decodes to the device ID
        decoded_id = decode_to_device_id(encoded_part)
        if decoded_id != device_id:
            return False

        # Verify the checksum
        expected_checksum = generate_checksum(device_id, encoded_part)
        return provided_checksum == expected_checksum

    except (ValueError, IndexError):
        return False


def extract_device_id_from_serial(serial_number: str) -> int:
    """
    Extract the Device ID from a Serial Number.

    Args:
        serial_number: Serial number (format: RM-XXXXXX-YYYY)

    Returns:
        Device ID if valid, raises ValueError otherwise
    """
    serial_clean = serial_number.upper().replace("-", "").replace(" ", "")

    if len(serial_clean) != 12 or not serial_clean.startswith("RM"):
        raise ValueError("Invalid serial number format")

    encoded_part = serial_clean[2:8]
    provided_checksum = serial_clean[8:12]

    device_id = decode_to_device_id(encoded_part)

    # Verify checksum
    expected_checksum = generate_checksum(device_id, encoded_part)
    if provided_checksum != expected_checksum:
        raise ValueError("Invalid serial number checksum")

    return device_id


def main():
    """Interactive CLI for generating and validating serial numbers."""
    print("=" * 60)
    print("  ROOMETRIX Serial Number Generator & Validator")
    print("=" * 60)
    print()

    while True:
        print("\nOptions:")
        print("  1. Generate Serial Number from Device ID")
        print("  2. Validate Device ID + Serial Number pair")
        print("  3. Extract Device ID from Serial Number")
        print("  4. Generate batch of test serial numbers")
        print("  5. Exit")
        print()

        choice = input("Select option (1-5): ").strip()

        if choice == "1":
            try:
                device_id = int(input("Enter Device ID (6 digits, e.g., 123456): ").strip())
                serial = generate_serial_number(device_id)
                print(f"\n Generated Serial Number: {serial}")
                print(f"   Device ID: {device_id}")
                print(f"   Serial Number (no dashes): {serial.replace('-', '')}")
            except ValueError as e:
                print(f"\n Error: {e}")

        elif choice == "2":
            try:
                device_id = int(input("Enter Device ID: ").strip())
                serial = input("Enter Serial Number: ").strip()

                if validate_serial_number(device_id, serial):
                    print(f"\n VALID! Device ID {device_id} matches Serial Number {serial}")
                else:
                    expected = generate_serial_number(device_id)
                    print(f"\n INVALID! The serial number does not match.")
                    print(f"   Expected Serial Number for Device ID {device_id}: {expected}")
            except ValueError as e:
                print(f"\n Error: {e}")

        elif choice == "3":
            try:
                serial = input("Enter Serial Number: ").strip()
                device_id = extract_device_id_from_serial(serial)
                print(f"\n Extracted Device ID: {device_id}")
                print(f"   Serial Number: {serial.upper()}")
            except ValueError as e:
                print(f"\n Error: {e}")

        elif choice == "4":
            print("\n Sample Device ID -> Serial Number pairs:")
            print("-" * 45)
            test_ids = [1, 100, 1000, 12345, 100000, 123456, 500000, 777777, 999999]
            for did in test_ids:
                serial = generate_serial_number(did)
                print(f"   {did:>6} -> {serial}")
            print("-" * 45)

        elif choice == "5":
            print("\nGoodbye! ")
            break

        else:
            print("\n Invalid option. Please select 1-5.")


if __name__ == "__main__":
    # If command line arguments provided, use them directly
    if len(sys.argv) > 1:
        if sys.argv[1] == "--generate" and len(sys.argv) > 2:
            try:
                device_id = int(sys.argv[2])
                print(generate_serial_number(device_id))
            except ValueError as e:
                print(f"Error: {e}", file=sys.stderr)
                sys.exit(1)
        elif sys.argv[1] == "--validate" and len(sys.argv) > 3:
            device_id = int(sys.argv[2])
            serial = sys.argv[3]
            if validate_serial_number(device_id, serial):
                print("VALID")
                sys.exit(0)
            else:
                print("INVALID")
                sys.exit(1)
        elif sys.argv[1] == "--extract" and len(sys.argv) > 2:
            try:
                device_id = extract_device_id_from_serial(sys.argv[2])
                print(device_id)
            except ValueError as e:
                print(f"Error: {e}", file=sys.stderr)
                sys.exit(1)
        else:
            print("Usage:")
            print("  python serial_generator.py                        # Interactive mode")
            print("  python serial_generator.py --generate <device_id> # Generate serial")
            print("  python serial_generator.py --validate <device_id> <serial>")
            print("  python serial_generator.py --extract <serial>     # Extract device ID")
    else:
        main()

