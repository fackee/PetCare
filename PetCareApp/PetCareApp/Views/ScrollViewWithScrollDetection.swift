//
//  ScrollViewWithScrollDetection.swift
//  PetCareApp
//
//  Created on 2024.
//

import SwiftUI

struct ScrollViewWithScrollDetection<Content: View>: UIViewControllerRepresentable {
    @Binding var isAtBottom: Bool
    let onScroll: (CGFloat) -> Void
    let content: Content
    
    init(isAtBottom: Binding<Bool>, onScroll: @escaping (CGFloat) -> Void, @ViewBuilder content: () -> Content) {
        self._isAtBottom = isAtBottom
        self.onScroll = onScroll
        self.content = content()
    }
    
    func makeUIViewController(context: Context) -> ScrollDetectionViewController<Content> {
        let controller = ScrollDetectionViewController<Content>()
        controller.onScroll = { [weak controller] in
            guard let controller = controller,
                  let scrollView = controller.scrollView else { return }
            
            let contentHeight = scrollView.contentSize.height
            let scrollOffset = scrollView.contentOffset.y
            let scrollViewHeight = scrollView.bounds.height
            let bottomOffset = max(0, contentHeight - scrollOffset - scrollViewHeight)
            
            DispatchQueue.main.async {
                onScroll(bottomOffset)
            }
        }
        return controller
    }
    
    func updateUIViewController(_ uiViewController: ScrollDetectionViewController<Content>, context: Context) {
        // 更新内容视图
        if uiViewController.hostingController == nil {
            let hostingController = UIHostingController(rootView: content)
            uiViewController.hostingController = hostingController
            uiViewController.addChild(hostingController)
            uiViewController.view.addSubview(hostingController.view)
            hostingController.view.translatesAutoresizingMaskIntoConstraints = false
            NSLayoutConstraint.activate([
                hostingController.view.topAnchor.constraint(equalTo: uiViewController.view.topAnchor),
                hostingController.view.leadingAnchor.constraint(equalTo: uiViewController.view.leadingAnchor),
                hostingController.view.trailingAnchor.constraint(equalTo: uiViewController.view.trailingAnchor),
                hostingController.view.bottomAnchor.constraint(equalTo: uiViewController.view.bottomAnchor)
            ])
            hostingController.didMove(toParent: uiViewController)
        } else {
            // 更新内容
            uiViewController.hostingController?.rootView = content
        }
        
        // 查找 ScrollView（延迟一点，确保视图已经渲染）
        let uiViewControllerRef = uiViewController
        let workItem = DispatchWorkItem {
            guard let hostingController = uiViewControllerRef.hostingController else { return }
            if let scrollView = self.findScrollView(in: hostingController.view) {
                if uiViewControllerRef.scrollView !== scrollView {
                    // 移除旧的观察者
                    if let oldScrollView = uiViewControllerRef.scrollView {
                        oldScrollView.removeObserver(uiViewControllerRef, forKeyPath: "contentOffset")
                        oldScrollView.delegate = nil
                    }
                    
                    // 设置新的观察者
                    uiViewControllerRef.scrollView = scrollView
                    scrollView.delegate = uiViewControllerRef
                    scrollView.addObserver(uiViewControllerRef, forKeyPath: "contentOffset", options: [.new], context: nil)
                    print("✅ 找到并监听 ScrollView")
                }
            } else {
                print("⚠️ 未找到 ScrollView")
            }
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.1, execute: workItem)
    }
    
    private func findScrollView(in view: UIView) -> UIScrollView? {
        if let scrollView = view as? UIScrollView {
            return scrollView
        }
        for subview in view.subviews {
            if let scrollView = findScrollView(in: subview) {
                return scrollView
            }
        }
        return nil
    }
}

class ScrollDetectionViewController<Content: View>: UIViewController, UIScrollViewDelegate {
    var scrollView: UIScrollView?
    var hostingController: UIHostingController<Content>?
    var onScroll: (() -> Void)?
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .clear
    }
    
    // MARK: - UIScrollViewDelegate
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        onScroll?()
    }
    
    override func observeValue(forKeyPath keyPath: String?, of object: Any?, change: [NSKeyValueChangeKey : Any]?, context: UnsafeMutableRawPointer?) {
        if keyPath == "contentOffset" {
            onScroll?()
        } else {
            super.observeValue(forKeyPath: keyPath, of: object, change: change, context: context)
        }
    }
    
    deinit {
        scrollView?.removeObserver(self, forKeyPath: "contentOffset")
        scrollView?.delegate = nil
    }
}

