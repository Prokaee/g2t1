# 🎵📶 Arduino BLE Media & Mode Control

This project implements **Bluetooth Low Energy (BLE)** services and characteristics for media playback control and environmental modes (Night Mode, Eco Mode, and Timed Playback). Designed for Arduino-based devices, it allows BLE central devices (like mobile apps or BLE terminals) to interact with the system in real time.

---

## 📡 BLE Services Overview

### 1. Media Control Service
**UUID:** `00001848-0000-1000-8000-00805F9B34FB`

This service exposes controls and metadata for media playback.

| Characteristic | UUID | Type | Properties | Description |
|----------------|------|------|------------|-------------|
| **Player Name** | `00002B93-0000-1000-8000-00805F9B34FB` | String | Read | Name of the media player |
| **Track Changed** | `00002B96-0000-1000-8000-00805F9B34FB` | Boolean | Notify | Notification when track changes |
| **Track Title** | `00002B97-0000-1000-8000-00805F9B34FB` | String | Read/Write | Title of the current track |
| **Track Duration** | `00002B98-0000-1000-8000-00805F9B34FB` | Unsigned Int | Read/Write | Duration of the track in ms |
| **Track Position** | `00002B99-0000-1000-8000-00805F9B34FB` | String (Integer) | Read/Write/WriteWithoutResponse | Current playback position |
| **Media State** | `00002BA3-0000-1000-8000-00805F9B34FB` | Int (8-bit) | Read/Write/Notify | Media state (e.g. Play, Pause) |
| **Content Control ID** | `00002BBA-0000-1000-8000-00805F9B34FB` | Byte | Read/Notify | ID for external content controllers |
| **Media Control Point** | `00002BA4-0000-1000-8000-00805F9B34FB` | Int (8-bit) | Read/Write/WriteWithoutResponse | Command input (Play, Pause, etc.) |
| **Opcodes Supported** | `00002BA5-0000-1000-8000-00805F9B34FB` | Bitfield (32-bit) | Read | Bitmask of supported commands |
| **Next Track Title** | `9e0e7978-d9f1-4758-afe2-13d61dcbbb75` | String | Read/Write | Title of the next track |
| **Playlist Name** | `b83edba1-1630-42f9-8a81-52ab2133fdf7` | String | Read/Write | Name of the playlist |
| **Is Playlist Active** | `c8e40012-198d-4a0a-9556-e8f732005bd6` | Boolean | Read/Write | Indicates if a playlist is active |

**Descriptors:**
- `Playlist Active`: `0x2901`
- `Next Track Title`: `0x2901`
- `Playlist Name`: `0x2901`

---

### 2. Mode Control Service
**UUID:** `c5bfa5a2-c16b-4bae-813d-13c323e0eff0`

This service manages system modes like **Night Mode** and **Eco Mode**.

| Characteristic | UUID | Type | Properties | Description |
|----------------|------|------|------------|-------------|
| **Night Mode Status** | `c4adea7b-98b7-4e40-9de9-aea8b736b6e5` | Boolean | Read/Write/Notify | Manually toggled night mode status |
| **Is Nighttime** | `544a8bab-0ea9-4ba5-885d-f1904b078b70` | Boolean | Read/Write | Whether current time is within night mode range |
| **Night Mode Start** | `b06d21c7-26c7-4928-8e0a-d5885d195b3c` | String (Minutes) | Read/Write | Night mode start time |
| **Night Mode End** | `d9110425-306b-4477-bd9a-2d4e9c7511a1` | String (Minutes) | Read/Write | Night mode end time |
| **Eco Mode Status** | `5629efbe-aacb-442a-a109-2228cc56cb5c` | Boolean | Read/Write | Indicates if Eco Mode is on |
| **Sensor Timeout** | `d731605c-3388-41b4-83a3-f7e83a78099a` | Unsigned Int (ms) | Read/Write | Time interval for motion sensor check |
| **Sensor Value** | `cb157d91-dd70-4a4b-8603-fe96a27bb927` | Boolean | Read/Notify | Motion sensor current value |
| **Next Timed Playback** | `8630d5ae-5cae-4a9f-8123-1489066f8c78` | String (ms) | Read/Write | Time for next scheduled playback |

**Descriptors:**
- `Night Mode Status`: `0x2901`
- `Night Mode Is Nighttime`: `0x2901`
- `Night Mode Start Time`: `0x2901`
- `Night Mode End Time`: `0x2901`
- `Eco Mode Status`: `0x2901`
- `Eco Mode Sensor Timeout`: `0x2901`
- `Eco Mode Sensor Value`: `0x2901`
- `Next Timed Playback`: `0x2901`

---

## 🔧 Setup & Usage

1. **Install Required Library**
   - [`ArduinoBLE`](https://www.arduino.cc/en/Reference/ArduinoBLE)

2. **Upload Code**
   - Flash your Arduino-compatible board with the code.

3. **Connect via BLE**
   - Use apps like **nRF Connect**, **LightBlue**, or a custom app to scan and interact with the device.
   - Subscribe to notifications, read values, and send commands.

---

## 🧠 Notes

- Characteristics using strings to represent numeric values (e.g., times in minutes or ms) are intended for human readability and simplicity.
- Use notifications for real-time updates (e.g., track change or motion detected).
- Bitfield in `Opcodes Supported` indicates command support (e.g., Play = bit 0, Pause = bit 1, etc.).

---

## 📜 License

This project is licensed under the MIT License.

---

## 🗣 Feedback & Contributions

Feel free to open issues or pull requests for improvements, questions, or additional feature support.