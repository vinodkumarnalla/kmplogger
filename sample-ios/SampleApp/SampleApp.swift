import SwiftUI
import SampleShared

@main
struct SampleApp: App {
  init() {
    ContentView.logging.start()
  }

  var body: some Scene {
    WindowGroup { ContentView() }
  }
}
