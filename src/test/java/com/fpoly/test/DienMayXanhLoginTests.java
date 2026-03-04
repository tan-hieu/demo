package com.fpoly.test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.fpoly.base.BaseTest;

public class DienMayXanhLoginTests extends BaseTest {

    // ====== LOCATOR (CẦN CHỈNH THEO DOM THỰC TẾ NẾU KHÁC) ======

    // Nút "Đăng nhập tài khoản" ở góc phải trên cùng
    private final By LOGIN_BUTTON =
            By.xpath("//a[contains(.,'Đăng nhập tài khoản') or contains(.,'Đăng nhập')]");

    // Ô nhập số điện thoại trong popup đăng nhập
    private final By PHONE_INPUT = By.id("txtPhoneNumber");

    // Nút "Tiếp tục"
    private final By CONTINUE_BUTTON =
            By.xpath("//button[contains(.,'Tiếp tục') or contains(.,'tiếp tục')]");

    // Text báo đã gửi OTP
    private final By OTP_SENT_TEXT =
            By.xpath("//*[contains(text(),'Mã xác nhận đã được gửi')]");

    // Element hiển thị lỗi gần ô SĐT
    private final By PHONE_ERROR_MESSAGE =
            By.xpath("//*[contains(@class,'error') or contains(@class,'err') or contains(@class,'validate') "
                    + "or contains(text(),'Số điện thoại trống') "
                    + "or contains(text(),'Số điện thoại không hợp lệ') "
                    + "or contains(text(),'không đúng định dạng')]");

    // Banner quảng cáo
    private final By POPUP_BANNER = By.cssSelector("div.popup-banner");

    // =================================================================
    // HÀM HỖ TRỢ DÙNG LẠI
    // =================================================================

    // Mở popup đăng nhập và chờ ô nhập SĐT
    private void openLoginPopup() {
        driver.get(BASE_URL); // về lại home mỗi test

        // Nếu có popup quảng cáo thì chờ nó biến mất
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(POPUP_BANNER));
        } catch (Exception ignored) {
            // không có popup hoặc nó tự tắt rất nhanh -> bỏ qua
        }

        WebElement loginBtn = wait.until(
                ExpectedConditions.elementToBeClickable(LOGIN_BUTTON)
        );
        loginBtn.click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(PHONE_INPUT));
    }

    // Nhập SĐT và bấm Tiếp tục
    private void enterPhoneAndClickContinue(String phoneNumber) {
        WebElement phoneInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(PHONE_INPUT)
        );
        phoneInput.clear();
        phoneInput.sendKeys(phoneNumber);

        // Nếu có reCAPTCHA, chờ bạn tick thủ công
        try {
            Thread.sleep(15000); // Chờ 15 giây để bạn tick "I'm not a robot"
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        WebElement continueBtn = wait.until(
                ExpectedConditions.elementToBeClickable(CONTINUE_BUTTON)
        );
        continueBtn.click();
    }

    // Lấy text lỗi ở ô SĐT (nếu có)
    private String getPhoneErrorText() {
        try {
            WebElement errorElement = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(PHONE_ERROR_MESSAGE)
            );
            return errorElement.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    // Kiểm tra đã sang màn hình OTP hay chưa
    private boolean isOtpScreenDisplayed() {
        try {
            WebElement otpText = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(OTP_SENT_TEXT)
            );
            return otpText.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // Kiểm tra nút "Tiếp tục" có được kích hoạt hay không
    private boolean isContinueButtonEnabled() {
        WebElement continueBtn = wait.until(
                ExpectedConditions.visibilityOfElementLocated(CONTINUE_BUTTON)
        );
        return continueBtn.isEnabled();
    }

    // =================================================================
    // TEST CASES
    // =================================================================

    // TC01 – Nhập SĐT hợp lệ (không báo lỗi)
    @Test
    public void TC01_validPhoneNumber_shouldNotShowError() {
        openLoginPopup();
        enterPhoneAndClickContinue("0795568318");
        String errorText = getPhoneErrorText();
        Assert.assertTrue(errorText.isEmpty(), "TC01: SĐT hợp lệ nhưng vẫn thấy lỗi: " + errorText);
    }

    // TC02 – SĐT ít hơn 10 số (phải báo lỗi)
    @Test
    public void TC02_shortPhoneNumber_shouldShowInvalidPhoneError() {
        openLoginPopup();
        enterPhoneAndClickContinue("09123");
        String errorText = getPhoneErrorText();
        Assert.assertTrue(
            errorText.contains("Số điện thoại không hợp lệ")
            || errorText.contains("không hợp lệ")
            || errorText.contains("sai định dạng"),
            "TC02: Không thấy lỗi hợp lệ. Thông báo thực tế: " + errorText
        );
    }

    // TC03 – SĐT chứa chữ cái: Expected = báo lỗi định dạng, không sang màn OTP
    @Test
    public void TC03_phoneContainsLetters_shouldShowFormatError() throws InterruptedException {
        openLoginPopup();

        // Lấy ô nhập SĐT
        WebElement phoneInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(PHONE_INPUT)
        );

        // Dùng JavaScript gán giá trị "09abc12345" (để trong ô thực sự có cả chữ và số)
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];",
                phoneInput,
                "09abc12345"
        );

        // (nếu cần reCAPTCHA) cho bạn thời gian tick
        Thread.sleep(15000);

        // Bấm Tiếp tục
        WebElement continueBtn = wait.until(
                ExpectedConditions.elementToBeClickable(CONTINUE_BUTTON)
        );
        continueBtn.click();

        String errorText = getPhoneErrorText();

        // Kiểm tra có thông báo lỗi định dạng / không hợp lệ
        Assert.assertTrue(
                errorText.contains("định dạng")
                        || errorText.contains("không hợp lệ")
                        || errorText.contains("Số điện thoại không hợp lệ")
                        || errorText.contains("không đúng định dạng"),
                "TC03: Không thấy lỗi định dạng. Thông báo thực tế: " + errorText
        );

        // Đảm bảo KHÔNG sang màn hình OTP
        Assert.assertFalse(
                isOtpScreenDisplayed(),
                "TC03: SĐT chứa chữ nhưng vẫn chuyển sang màn OTP."
        );
    }

    // TC04 – SĐT để trống (phải báo lỗi)
    @Test
    public void TC04_emptyPhone_shouldAskToEnterPhoneNumber() {
        openLoginPopup();
        enterPhoneAndClickContinue("");
        String errorText = getPhoneErrorText();
        Assert.assertTrue(
            errorText.contains("Vui lòng nhập số điện thoại")
            || errorText.contains("không được để trống")
            || errorText.contains("bắt buộc"),
            "TC04: Không thấy cảnh báo nhập SĐT. Thông báo thực tế: " + errorText
        );
    }

    // TC05 – SĐT ký tự đặc biệt: Expected = không cho tiếp tục + báo lỗi
    @Test
    public void TC05_phoneWithSpecialChars_shouldNotContinueAndShowError() throws InterruptedException {
        openLoginPopup();

        // Lấy ô nhập SĐT
        WebElement phoneInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(PHONE_INPUT)
        );

        // Dùng JavaScript gán giá trị có ký tự đặc biệt
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];",
                phoneInput,
                "09012###89"
        );

        // Cho thời gian tick reCAPTCHA nếu có
        Thread.sleep(15000);

        // Bấm Tiếp tục
        WebElement continueBtn = wait.until(
                ExpectedConditions.elementToBeClickable(CONTINUE_BUTTON)
        );
        continueBtn.click();

        String errorText = getPhoneErrorText();

        // Phải có lỗi hiển thị
        Assert.assertFalse(
                errorText.isEmpty(),
                "TC05: Không thấy lỗi khi nhập SĐT có ký tự đặc biệt."
        );

        // Không được sang màn OTP
        Assert.assertFalse(
                isOtpScreenDisplayed(),
                "TC05: SĐT chứa ký tự đặc biệt nhưng vẫn sang màn OTP."
        );
    }

    // TC01 – Nhập SĐT hợp lệ (định dạng đúng)
    // Expected: Không hiển thị thông báo lỗi SĐT
    //     @Test
    //     public void TC01_validPhoneNumber_shouldBeAcceptedWithoutError() {
    //         openLoginPopup();
    //         enterPhoneAndClickContinue("0795568318");

    //         String errorText = getPhoneErrorText();

    //         Assert.assertTrue(
    //                 errorText.isEmpty(),
    //                 "TC01: SĐT hợp lệ nhưng vẫn thấy lỗi: " + errorText
    //         );
    //     }

    // TC02 – SĐT ít hơn 10 số
    // Input: “09123”
    // Expected: lỗi "Số điện thoại không hợp lệ"
    //     @Test
    //     public void TC02_shortPhoneNumber_shouldShowInvalidPhoneError() {
    //         openLoginPopup();
    //         enterPhoneAndClickContinue("09123");

    //         String errorText = getPhoneErrorText();

    //         Assert.assertTrue(
    //                 errorText.contains("Số điện thoại không hợp lệ")
    //                         || errorText.contains("không hợp lệ")
    //                         || errorText.contains("sai định dạng"),
    //                 "TC02: Không thấy lỗi hợp lệ. Thông báo thực tế: " + errorText
    //         );

    //         Assert.assertFalse(
    //                 isOtpScreenDisplayed(),
    //                 "TC02: SĐT sai nhưng vẫn chuyển sang màn OTP."
    //         );
    //     }

    // TC03 – SĐT chứa chữ cái
    // Input: “09abc12345”
    // Expected: lỗi định dạng
    //     @Test
    //     public void TC03_phoneContainsLetters_shouldShowFormatError() {
    //         openLoginPopup();
    //         enterPhoneAndClickContinue("09abc12345");

    //         String errorText = getPhoneErrorText();

    //         Assert.assertTrue(
    //                 errorText.contains("định dạng")
    //                         || errorText.contains("không hợp lệ")
    //                         || errorText.contains("Số điện thoại không hợp lệ"),
    //                 "TC03: Không thấy lỗi định dạng. Thông báo thực tế: " + errorText
    //         );

    //         Assert.assertFalse(
    //                 isOtpScreenDisplayed(),
    //                 "TC03: SĐT chứa chữ nhưng vẫn chuyển sang màn OTP."
    //         );
    //     }

    // TC04 – SĐT để trống
    // Input: ""
    // Expected: lỗi “Vui lòng nhập số điện thoại”
    //     @Test
    //     public void TC04_emptyPhone_shouldAskToEnterPhoneNumber() {
    //         openLoginPopup();
    //         enterPhoneAndClickContinue("");

    //         String errorText = getPhoneErrorText();

    //         Assert.assertTrue(
    //                 errorText.contains("Vui lòng nhập số điện thoại")
    //                         || errorText.contains("không được để trống")
    //                         || errorText.contains("bắt buộc"),
    //                 "TC04: Không thấy cảnh báo nhập SĐT. Thông báo thực tế: " + errorText
    //         );

    //         Assert.assertFalse(
    //                 isOtpScreenDisplayed(),
    //                 "TC04: Để trống SĐT nhưng vẫn chuyển sang màn OTP."
    //         );
    //     }

    // TC05 – SĐT ký tự đặc biệt
    // Input: “09012###89”
    // Expected: không cho tiếp tục + báo lỗi
    //     @Test
    //     public void TC05_phoneWithSpecialChars_shouldNotContinueAndShowError() {
    //         openLoginPopup();
    //         enterPhoneAndClickContinue("09012###89");

    //         String errorText = getPhoneErrorText();

    //         Assert.assertFalse(
    //                 errorText.isEmpty(),
    //                 "TC05: Không thấy lỗi khi nhập SĐT có ký tự đặc biệt."
    //         );

    //         Assert.assertFalse(
    //                 isOtpScreenDisplayed(),
    //                 "TC05: SĐT chứa ký tự đặc biệt nhưng vẫn sang màn OTP."
    //         );
    //     }
}
