import SwiftUI
import Shared

struct DashboardView: View {
    @State private var data: DashboardData? = nil
    private let userRole = UserRole.tenant
    private let repository = SharedKoinProviderKt.getKoin().get(objCClass: DashboardRepository.self) as! DashboardRepository

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let dashboard = data {
                    Text(dashboard.greeting)
                        .font(.title2)
                        .bold()

                    if let subtitle = dashboard.heroSubtitle, !subtitle.isEmpty {
                        Text(subtitle.uppercased())
                            .font(.caption)
                            .foregroundColor(.white)
                            .padding(.vertical, 6)
                            .padding(.horizontal, 12)
                            .background(Color.blue.opacity(0.2))
                            .cornerRadius(12)
                    }

                    Text(dashboard.propertyAddress)
                        .font(.subheadline)
                        .foregroundColor(.gray)

                    if Bool(truncating: dashboard.showPayNow) {
                        Button(dashboard.payNowLabel ?? "Pay Now") {}
                            .buttonStyle(.borderedProminent)
                    }

                    Button(dashboard.maintenanceActionLabel) {}
                        .buttonStyle(.bordered)

                    if let metrics = dashboard.metrics {
                        MetricsView(title: dashboard.metricsTitle, metrics: metrics)
                    }

                    if !dashboard.quickActions.isEmpty {
                        Text(dashboard.quickActionsTitle)
                            .font(.headline)
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 12) {
                                ForEach(dashboard.quickActions, id: \.id) { action in
                                    Text(action.label)
                                        .padding()
                                        .background(Color.white)
                                        .cornerRadius(12)
                                        .shadow(radius: 2)
                                }
                            }
                        }
                    }

                    if !dashboard.notifications.isEmpty {
                        Text(dashboard.notificationsTitle)
                            .font(.headline)
                        VStack(spacing: 12) {
                            ForEach(dashboard.notifications, id: \.id) { notification in
                                NotificationCard(notification: notification)
                            }
                        }
                    }

                    if Bool(truncating: dashboard.showRecent) && !dashboard.recentActivities.isEmpty {
                        Text(dashboard.recentTitle)
                            .font(.headline)
                        VStack(spacing: 12) {
                            ForEach(dashboard.recentActivities, id: \.id) { notification in
                                NotificationCard(notification: notification)
                            }
                        }
                    }
                } else {
                    ProgressView()
                        .task {
                            await loadDashboard()
                        }
                }
            }
            .padding()
            .background(Color(UIColor.systemGroupedBackground))
        }
        .navigationTitle("Dashboard")
    }

    private func loadDashboard() async {
        if let result = try? await repository.fetchDashboard(role: userRole) {
            data = result
        }
    }
}

private struct MetricsView: View {
    let title: String
    let metrics: DashboardMetrics

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(title)
                .font(.headline)
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 12), count: 2), spacing: 12) {
                MetricTile(title: "Total Properties", value: "\(metrics.totalProperties)")
                MetricTile(title: "Active Leases", value: "\(metrics.activeLeases)")
                MetricTile(title: "Occupancy", value: "\(metrics.occupancy)%")
                MetricTile(title: "Rent Collected", value: "$\(metrics.rentCollected)")
                MetricTile(title: "Rent Pending", value: "$\(metrics.rentPending)")
                MetricTile(title: "Rent Overdue", value: "$\(metrics.rentOverdue)")
            }
        }
        .padding()
        .background(Color.white)
        .cornerRadius(16)
        .shadow(radius: 2)
    }
}

private struct MetricTile: View {
    let title: String
    let value: String

    var body: some View {
        VStack(alignment: .leading) {
            Text(title)
                .font(.caption)
                .foregroundColor(.gray)
            Text(value)
                .font(.headline)
        }
        .padding()
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color(UIColor.secondarySystemBackground))
        .cornerRadius(12)
    }
}

private struct NotificationCard: View {
    let notification: DashboardNotification

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(notification.title)
                .font(.headline)
            Text(notification.message)
                .font(.subheadline)
                .foregroundColor(.gray)
            Text(notification.date)
                .font(.caption)
                .foregroundColor(.gray)
        }
        .padding()
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.white)
        .cornerRadius(16)
        .shadow(radius: 2)
    }
}
