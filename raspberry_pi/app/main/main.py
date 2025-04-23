import asyncio

async def setup():
    # TODO: Manger hier instanzieren, ggf db anlegen passiert dz im Config
    # zb. ble_arduino = BLE_Arduino()
    #     rest_backend = RestBackend()
    #     
    pass # placeholder 


async def loop():
    while True:
        # TODO: Alles was Loopen soll hier reinpacken, nicht sicher ob der asnyc sein muss glaube nicht
        # check BLE updates   -> in statefile speichern
        # check REST updates  -> in statefile speichern
        # manage playback
        pass # placeholder

async def main():
    await setup()
    await loop() 


if __name__ == "__main__":
    asyncio.run(main())
