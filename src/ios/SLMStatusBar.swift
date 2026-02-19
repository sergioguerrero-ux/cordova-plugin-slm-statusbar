import UIKit

@objc(SLMStatusBar) class SLMStatusBar: CDVPlugin {

    private var statusBarBackgroundView: UIView?
    private var isHidden = false
    private var currentStyle: UIStatusBarStyle = .default

    // MARK: - setStyle

    @objc(setStyle:)
    func setStyle(command: CDVInvokedUrlCommand) {
        let style = command.arguments[0] as? String ?? "default"

        DispatchQueue.main.async {
            switch style {
            case "lightContent":
                self.currentStyle = .lightContent
            case "darkContent":
                if #available(iOS 13.0, *) {
                    self.currentStyle = .darkContent
                } else {
                    self.currentStyle = .default
                }
            default:
                self.currentStyle = .default
            }

            self.setNeedsStatusBarUpdate()

            let info: [String: Any] = ["style": style]
            let result = CDVPluginResult(status: CDVCommandStatus_OK, messageAs: info)
            self.commandDelegate.send(result, callbackId: command.callbackId)
        }
    }

    // MARK: - setBackgroundColor

    @objc(setBackgroundColor:)
    func setBackgroundColor(command: CDVInvokedUrlCommand) {
        let colorHex = command.arguments[0] as? String ?? "#000000"

        DispatchQueue.main.async {
            let color = self.colorFromHex(colorHex)

            if self.statusBarBackgroundView == nil {
                if let statusBarFrame = self.getStatusBarFrame() {
                    let bgView = UIView(frame: statusBarFrame)
                    bgView.autoresizingMask = [.flexibleWidth, .flexibleBottomMargin]
                    self.viewController.view.addSubview(bgView)
                    self.statusBarBackgroundView = bgView
                }
            }

            self.statusBarBackgroundView?.backgroundColor = color

            let info: [String: Any] = ["color": colorHex]
            let result = CDVPluginResult(status: CDVCommandStatus_OK, messageAs: info)
            self.commandDelegate.send(result, callbackId: command.callbackId)
        }
    }

    // MARK: - show

    @objc(show:)
    func show(command: CDVInvokedUrlCommand) {
        DispatchQueue.main.async {
            self.isHidden = false
            self.setNeedsStatusBarUpdate()

            let info: [String: Any] = ["visible": true]
            let result = CDVPluginResult(status: CDVCommandStatus_OK, messageAs: info)
            self.commandDelegate.send(result, callbackId: command.callbackId)
        }
    }

    // MARK: - hide

    @objc(hide:)
    func hide(command: CDVInvokedUrlCommand) {
        DispatchQueue.main.async {
            self.isHidden = true
            self.setNeedsStatusBarUpdate()

            let info: [String: Any] = ["visible": false]
            let result = CDVPluginResult(status: CDVCommandStatus_OK, messageAs: info)
            self.commandDelegate.send(result, callbackId: command.callbackId)
        }
    }

    // MARK: - setOverlaysWebView

    @objc(setOverlaysWebView:)
    func setOverlaysWebView(command: CDVInvokedUrlCommand) {
        let overlay = command.arguments[0] as? Bool ?? false

        DispatchQueue.main.async {
            if overlay {
                self.webView.frame = self.viewController.view.bounds
            } else {
                if let statusBarFrame = self.getStatusBarFrame() {
                    var frame = self.viewController.view.bounds
                    frame.origin.y = statusBarFrame.height
                    frame.size.height -= statusBarFrame.height
                    self.webView.frame = frame
                }
            }

            let info: [String: Any] = ["overlays": overlay]
            let result = CDVPluginResult(status: CDVCommandStatus_OK, messageAs: info)
            self.commandDelegate.send(result, callbackId: command.callbackId)
        }
    }

    // MARK: - getHeight

    @objc(getHeight:)
    func getHeight(command: CDVInvokedUrlCommand) {
        DispatchQueue.main.async {
            var height: CGFloat = 0

            if #available(iOS 13.0, *) {
                if let windowScene = self.viewController.view.window?.windowScene {
                    height = windowScene.statusBarManager?.statusBarFrame.height ?? 0
                }
            } else {
                height = UIApplication.shared.statusBarFrame.height
            }

            let info: [String: Any] = ["height": height]
            let result = CDVPluginResult(status: CDVCommandStatus_OK, messageAs: info)
            self.commandDelegate.send(result, callbackId: command.callbackId)
        }
    }

    // MARK: - Helpers

    private func setNeedsStatusBarUpdate() {
        viewController.setNeedsStatusBarAppearanceUpdate()
    }

    private func getStatusBarFrame() -> CGRect? {
        if #available(iOS 13.0, *) {
            return viewController.view.window?.windowScene?.statusBarManager?.statusBarFrame
        } else {
            return UIApplication.shared.statusBarFrame
        }
    }

    private func colorFromHex(_ hex: String) -> UIColor {
        var hexSanitized = hex.trimmingCharacters(in: .whitespacesAndNewlines)
        hexSanitized = hexSanitized.replacingOccurrences(of: "#", with: "")

        var rgb: UInt64 = 0
        Scanner(string: hexSanitized).scanHexInt64(&rgb)

        let r = CGFloat((rgb & 0xFF0000) >> 16) / 255.0
        let g = CGFloat((rgb & 0x00FF00) >> 8) / 255.0
        let b = CGFloat(rgb & 0x0000FF) / 255.0

        return UIColor(red: r, green: g, blue: b, alpha: 1.0)
    }
}
