from playwright.sync_api import sync_playwright
import os

def run_cuj(page):
    # Navigate to login page
    print("Navigating to Login Page...")
    page.goto("http://localhost:8080/login")
    page.wait_for_timeout(1000)
    page.screenshot(path="/home/jules/verification/screenshots/1_login_page.png")

    # Enter credentials for admin
    print("Logging in as admin...")
    page.fill("#username", "admin")
    page.wait_for_timeout(500)
    page.fill("#password", "password")
    page.wait_for_timeout(500)
    page.click("button[type='submit']")
    page.wait_for_timeout(1500)

    # We should now be on the Dashboard
    print("Viewing Workbench...")
    page.screenshot(path="/home/jules/verification/screenshots/2_dashboard_workbench.png")
    page.wait_for_timeout(1000)

    # Click on Approvals sidebar button
    print("Clicking Approvals Tab...")
    page.click("button:has-text('Approvals Dashboard')")
    page.wait_for_timeout(1000)
    page.screenshot(path="/home/jules/verification/screenshots/3_dashboard_approvals.png")

    # Click on System Configuration sidebar button
    print("Clicking Configurations Tab...")
    page.click("button:has-text('System Configuration')")
    page.wait_for_timeout(1000)
    page.screenshot(path="/home/jules/verification/screenshots/4_dashboard_configs.png")

    # Click on User Maintenance sidebar button
    print("Clicking User Maintenance Tab...")
    page.click("button:has-text('User Maintenance')")
    page.wait_for_timeout(1000)
    page.screenshot(path="/home/jules/verification/screenshots/5_dashboard_users.png")

    # Click on Exports sidebar button
    print("Clicking Exports Tab...")
    page.click("button:has-text('Exports & Guides')")
    page.wait_for_timeout(1000)
    page.screenshot(path="/home/jules/verification/screenshots/6_dashboard_exports.png")

    # Capture key final state
    page.screenshot(path="/home/jules/verification/screenshots/verification.png")
    print("CUJ completed successfully!")

if __name__ == "__main__":
    with sync_playwright() as p:
        browser = p.chromium.launch(headless=True)
        context = browser.new_context(
            record_video_dir="/home/jules/verification/videos"
        )
        page = context.new_page()
        try:
            run_cuj(page)
        finally:
            context.close()
            browser.close()
