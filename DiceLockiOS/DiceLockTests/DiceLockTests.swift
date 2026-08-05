import XCTest
@testable import DiceLock

final class DiceAssignerTests: XCTestCase {
    func testAssignsMultipleDiceGroups() {
        let ids = (1...8).map { "app\($0)" }
        let assignments = DiceAssigner.assignDiceNumbers(for: ids)
        XCTAssertEqual(assignments[0], (0, 1))
        XCTAssertEqual(assignments[5], (0, 6))
        XCTAssertEqual(assignments[6], (1, 1))
    }
}

final class TimeFormatterTests: XCTestCase {
    func testFormatting() {
        XCTAssertEqual(TimeFormatter.format(minutes: 0), "0 mins")
        XCTAssertEqual(TimeFormatter.format(minutes: 45), "45 mins")
        XCTAssertEqual(TimeFormatter.format(minutes: 75), "1h 15m")
    }
}
