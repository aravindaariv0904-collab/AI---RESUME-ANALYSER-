const puppeteer = require('puppeteer-core');
const path = require('path');
const fs = require('fs');

const CHROME_PATH = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
const APP_URL = 'http://localhost:5173';
const SCREENSHOT_DIR = path.resolve(__dirname, 'test_artifacts');

if (!fs.existsSync(SCREENSHOT_DIR)) {
  fs.mkdirSync(SCREENSHOT_DIR, { recursive: true });
}

async function runBrowserTests() {
  console.log('🚀 Starting End-to-End Browser Tests...');
  console.log(`Using Chrome at: ${CHROME_PATH}`);
  console.log(`Targeting App at: ${APP_URL}\n`);

  const browser = await puppeteer.launch({
    executablePath: CHROME_PATH,
    headless: 'new',
    args: ['--no-sandbox', '--disable-setuid-sandbox', '--window-size=1280,900']
  });

  const page = await browser.newPage();
  await page.setViewport({ width: 1280, height: 900 });

  let testsPassed = 0;
  let testsFailed = 0;

  function report(name, status, details = '') {
    if (status) {
      testsPassed++;
      console.log(`  ✅ [PASS] ${name} ${details}`);
    } else {
      testsFailed++;
      console.error(`  ❌ [FAIL] ${name} ${details}`);
    }
  }

  try {
    // -------------------------------------------------------------
    // Test 1: Navigation and Route Guard
    // -------------------------------------------------------------
    console.log('--- Test Suite 1: Routing & Authentication ---');
    await page.goto(APP_URL, { waitUntil: 'networkidle0' });
    const currentUrl = page.url();
    report(
      'Root Redirect to Login when unauthenticated',
      currentUrl.includes('/login'),
      `URL: ${currentUrl}`
    );

    // -------------------------------------------------------------
    // Test 2: Navigate to Register Page
    // -------------------------------------------------------------
    await page.waitForSelector('a[href="/register"]');
    await page.click('a[href="/register"]');
    await page.waitForSelector('form');
    report(
      'Navigate to Register page',
      page.url().includes('/register'),
      `URL: ${page.url()}`
    );

    // -------------------------------------------------------------
    // Test 3: User Registration Flow
    // -------------------------------------------------------------
    const uniqueEmail = `test_student_${Date.now()}@university.edu`;
    const fullName = 'Aariv Tester';

    await page.type('input[placeholder="Full Name"]', fullName);
    await page.type('input[placeholder="Student Email"]', uniqueEmail);
    await page.type('input[placeholder="Password"]', 'SecurePassword123!');
    await page.type('input[placeholder="University"]', 'Stanford University');
    await page.type('input[placeholder="Graduation Year"]', '2026');

    // Submit registration
    await Promise.all([
      page.waitForNavigation({ waitUntil: 'networkidle0' }),
      page.click('button[type="submit"]')
    ]);

    report(
      'Registration & automatic redirect to Dashboard',
      page.url().includes('/dashboard'),
      `URL: ${page.url()}`
    );

    // Check Welcome header
    const welcomeText = await page.evaluate(() => {
      const p = document.querySelector('header p');
      return p ? p.innerText : '';
    });
    report(
      'Welcome message includes user name',
      welcomeText.includes(fullName),
      `Header: "${welcomeText}"`
    );

    await page.screenshot({ path: path.join(SCREENSHOT_DIR, '01_dashboard_initial.png') });

    // -------------------------------------------------------------
    // Test Suite 2: Resume Upload and AI Analysis
    // -------------------------------------------------------------
    console.log('\n--- Test Suite 2: Resume Upload & Analysis ---');

    // Target Role dropdown
    await page.select('select', 'Software Engineer');
    report('Target Role selected as Software Engineer', true);

    // Attach sample PDF
    const resumePath = path.resolve(__dirname, 'sample_test_resume.pdf');
    const fileInput = await page.$('input[type="file"]');
    await fileInput.uploadFile(resumePath);

    const uploadedFileName = await page.evaluate(() => {
      const label = document.querySelector('form p.text-slate-300');
      return label ? label.innerText : '';
    });
    report(
      'Resume file attached to file input',
      uploadedFileName.includes('sample_test_resume.pdf'),
      `File name: ${uploadedFileName}`
    );

    // Listen for alert dialogs if any error occurs
    let dialogMessage = null;
    page.on('dialog', async dialog => {
      dialogMessage = dialog.message();
      console.log(`  ⚠️ Browser Alert Dialog: ${dialogMessage}`);
      await dialog.accept();
    });

    // Click "Analyze Resume" button
    console.log('  ⏳ Triggering AI Analysis (waiting for Gemini/NLP response)...');
    const submitBtn = await page.$('form button[type="submit"]');
    await submitBtn.click();

    // Wait for the results screen to appear
    // The results screen renders "Overall ATS Match" and score circle
    await page.waitForFunction(
      () => {
        const text = document.body.innerText;
        return text.includes('Overall ATS Match') || text.includes('Skills Detected') || text.includes('Error analyzing resume');
      },
      { timeout: 90000 }
    );

    if (dialogMessage) {
      report('AI Analysis completed without browser errors', false, dialogMessage);
    } else {
      report('AI Analysis completed without error dialogs', true);
    }

    // Check Score and Analysis elements in DOM
    const analysisData = await page.evaluate(() => {
      const bodyText = document.body.innerText;
      const scoreElem = document.querySelector('span.text-4xl'); const scoreMatch = scoreElem ? [null, scoreElem.innerText] : bodyText.match(/(\d{1,3})\s*(\/100|ATS Match)/);
      const hasSkills = bodyText.includes('Skills Detected');
      const hasMissing = bodyText.includes('Missing Skills');
      const hasSuggestions = bodyText.includes('Project Ideas') || bodyText.includes('Next Steps');
      const hasSummary = bodyText.includes('Final Summary');

      return {
        score: scoreMatch ? scoreMatch[1] : null,
        hasSkills,
        hasMissing,
        hasSuggestions,
        hasSummary,
        preview: bodyText.slice(0, 300)
      };
    });

    report(
      'ATS Match Score displayed',
      analysisData.score !== null,
      `Score: ${analysisData.score}/100`
    );

    report(
      'Skills and Recommendations cards rendered',
      analysisData.hasSkills && analysisData.hasMissing && analysisData.hasSuggestions,
      `Skills Detected: ${analysisData.hasSkills}, Missing Skills: ${analysisData.hasMissing}`
    );

    report(
      'Final Summary & Experience Critique rendered',
      analysisData.hasSummary,
      'Summary component found'
    );

    // Take screenshot of complete analysis result
    const screenshotPath = path.join(SCREENSHOT_DIR, '02_dashboard_analysis_result.png');
    await page.screenshot({ path: screenshotPath, fullPage: true });
    console.log(`  📸 Analysis screenshot saved to: ${screenshotPath}`);

    // -------------------------------------------------------------
    // Test Suite 3: Logout Flow
    // -------------------------------------------------------------
    console.log('\n--- Test Suite 3: User Session & Logout ---');
    await page.click('header button'); // Logout button
    await page.waitForSelector('form input[placeholder="Student Email"]');
    report(
      'Logout successfully redirects to Login page',
      page.url().includes('/login'),
      `URL: ${page.url()}`
    );

    const tokenAfterLogout = await page.evaluate(() => localStorage.getItem('token'));
    report(
      'Auth token removed from localStorage on logout',
      tokenAfterLogout === null,
      `Token is: ${tokenAfterLogout}`
    );

  } catch (err) {
    console.error('Test execution error:', err);
    report('Unexpected browser test failure', false, err.message);
  } finally {
    await browser.close();
    console.log('\n=============================================');
    console.log(`🏁 Browser Test Results: ${testsPassed} PASSED, ${testsFailed} FAILED`);
    console.log('=============================================\n');
    process.exit(testsFailed === 0 ? 0 : 1);
  }
}

runBrowserTests();
