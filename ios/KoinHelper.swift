import Foundation
import Shared

final class KoinHelper {
    static let shared = KoinHelper()
    private init() {}

    func start() {
        _ = SharedInitKoinKt.initKoin(platformModule: SharedPlatformModuleKt.iosPlatformModule(), additionalModules: [])
    }
}
