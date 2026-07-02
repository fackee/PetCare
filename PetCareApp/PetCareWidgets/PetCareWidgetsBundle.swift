//
//  PetCareWidgetsBundle.swift
//  PetCareWidgets
//
//  Created by zhujianxin04 on 2025/12/21.
//

import WidgetKit
import SwiftUI

@main
struct PetCareWidgetsBundle: WidgetBundle {
    var body: some Widget {
        PetCareWidgets()
        PetCareWidgetsControl()
        PetActivityLiveActivity()  // 灵动岛 Live Activity
    }
}
