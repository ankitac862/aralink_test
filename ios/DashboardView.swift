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
                    let quickActions = dashboard.quickActions as? [DashboardQuickAction] ?? []
                    let notifications = dashboard.notifications as? [DashboardNotification] ?? []
                    let recent = dashboard.recentActivities as? [DashboardNotification] ?? []
                    let summary = dashboard.summaryMetrics as? [DashboardSummaryMetric] ?? []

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
                        .font(.headline)
                    if let secondary = dashboard.propertySecondary, !secondary.isEmpty {
                        Text(secondary)
                            .font(.subheadline)
                            .foregroundColor(.gray)
                    }

                    Text(dashboard.rentStatus)
                        .font(.title3)
                        .bold()
                    if let detail = dashboard.rentDetail, !detail.isEmpty {
                        Text(detail)
                            .font(.subheadline)
                            .foregroundColor(.gray)
                    }
                    if Bool(truncating: dashboard.showPayNow) {
                        Button(dashboard.payNowLabel ?? "Pay Now") {}
                            .buttonStyle(.borderedProminent)
                    }

                    Button(dashboard.maintenanceActionLabel) {}
                        .buttonStyle(.bordered)

                    if !summary.isEmpty {
                        SummaryMetricsView(metrics: summary)
                    }

                    if let rent = dashboard.rentDistribution {
                        RentDistributionView(rent: rent, title: dashboard.rentCollectionTitle)
                    }

                    if !quickActions.isEmpty {
                        Text(dashboard.quickActionsTitle)
                            .font(.headline)
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 12) {
                                ForEach(quickActions, id: \.id) { action in
                                    Text(action.label)
                                        .padding()
                                        .background(Color.white)
                                        .cornerRadius(12)
                                        .shadow(radius: 2)
                                }
                            }
                        }
                    }

                    if !notifications.isEmpty {
                        Text(dashboard.notificationsTitle)
                            .font(.headline)
                        VStack(spacing: 12) {
                            ForEach(notifications, id: \.id) { notification in
                                NotificationCard(notification: notification)
                            }
                        }
                    }

                    if Bool(truncating: dashboard.showRecent) && !recent.isEmpty {
                        Text(dashboard.recentTitle)
                            .font(.headline)
                        VStack(spacing: 12) {
                            ForEach(recent, id: \.id) { notification in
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
private struct NotificationCard: View {
    let notification: DashboardNotification

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(notification.title)
                .font(.headline)
            Text(notification.message)
                .font(.subheadline)
                .foregroundColor(.gray)
            if let amount = notification.amount, !amount.isEmpty {
                Text(amount)
                    .font(.caption)
                    .bold()
            }
            if !notification.date.isEmpty {
                Text(notification.date)
                    .font(.caption)
                    .foregroundColor(.gray)
            }
        }
        .padding()
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.white)
        .cornerRadius(16)
        .shadow(radius: 2)
    }
}

private struct SummaryMetricsView: View {
    let metrics: [DashboardSummaryMetric]

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("At a glance")
                .font(.headline)
            HStack(spacing: 12) {
                ForEach(metrics, id: \.id) { metric in
                    VStack(alignment: .leading) {
                        Text(metric.label)
                            .font(.caption)
                            .foregroundColor(.gray)
                        Text(metric.value)
                            .font(.headline)
                    }
                    .padding()
                    .frame(maxWidth: .infinity)
                    .background(Color(UIColor.secondarySystemBackground))
                    .cornerRadius(12)
                }
            }
        }
        .padding()
        .background(Color.white)
        .cornerRadius(16)
        .shadow(radius: 2)
    }
}

private struct RentDistributionView: View {
    let rent: DashboardRentDistribution
    let title: String

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(title)
                .font(.headline)
            Text("Collected: $\(Int(rent.collected))")
            Text("Pending: $\(Int(rent.pending))")
            Text("Overdue: $\(Int(rent.overdue))")
        }
        .padding()
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.white)
        .cornerRadius(16)
        .shadow(radius: 2)
    }
}
