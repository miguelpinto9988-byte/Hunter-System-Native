"""Render the actual local viewer, including the fallback image for non-JS previews."""
from pathlib import Path
from playwright.sync_api import sync_playwright
import os

assets=Path(__file__).resolve().parents[2]/'app/src/main/assets/bodymap3d'
url=(assets/'hunter-body-map-v1.html').as_uri()
launch=dict(executable_path=os.getenv('CHROMIUM'),args=['--no-sandbox','--disable-gpu','--disable-webgl','--disable-dev-shm-usage'])

if __name__=='__main__':
    with sync_playwright() as engine:
        browser=engine.chromium.launch(**launch)
        page=browser.new_page(viewport=dict(width=1100,height=900),offline=True)
        page.on('pageerror',lambda error: print(error))
        page.goto(url)
        page.wait_for_selector('#fallback',state='hidden',timeout=5000)
        page.screenshot(path='/tmp/front.png')
        page.screenshot(path='/tmp/poster.png',clip=dict(x=221,y=110,width=350,height=725))
        for key in ['side','back']:
            page.click('#'+key)
            page.wait_for_timeout(180)
            page.screenshot(path='/tmp/'+key+'.png',clip=dict(x=173,y=110,width=450,height=725))
        browser.close()
