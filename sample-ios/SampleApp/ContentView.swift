import SwiftUI
import SampleShared

struct ContentView: View {
  // Shared with SampleApp so the trees are planted once.
  static let logging = SampleLogging()

  @State private var screen = ContentView.logging.screenLines()

  var body: some View {
    ScrollView {
      VStack(alignment: .leading, spacing: 12) {
        action("Log every level") { $0.logEveryLevel() }
        action("Formatted message") { $0.logFormatted() }
        action("Log an exception") { $0.logException() }
        action("Explicit and one-time tags") { $0.logTags() }
        action("Long message") { $0.logLongMessage() }
        action("Log through asTree()") { $0.logThroughAsTree() }
        Button("Log from a background queue") {
          DispatchQueue.global().async {
            ContentView.logging.logFromBackgroundThread()
            DispatchQueue.main.async { refresh() }
          }
        }
        action("Clear screen") { $0.clearScreen() }
        Divider()
        Text(screen).font(.system(.footnote, design: .monospaced))
      }
      .padding()
      .frame(maxWidth: .infinity, alignment: .leading)
    }
  }

  private func action(_ title: String, _ run: @escaping (SampleLogging) -> Void) -> some View {
    Button(title) {
      run(ContentView.logging)
      refresh()
    }
    .buttonStyle(.bordered)
  }

  private func refresh() {
    screen = ContentView.logging.screenLines()
  }
}
