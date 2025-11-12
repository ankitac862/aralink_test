import SwiftUI
import Shared

struct LoginView: View {
    @State private var email: String = ""
    @State private var password: String = ""
    @State private var navigateToDashboard = false
    @State private var showError = false
    @State private var errorMessage = ""

    private let auth = SharedKoinProviderKt.getKoin().get(objCClass: UserAuth.self) as! UserAuth

    var body: some View {
        NavigationStack {
            VStack(spacing: 16) {
                Text("Welcome Back")
                    .font(.title)
                    .bold()

                Text("Log in to manage your properties")
                    .font(.subheadline)
                    .foregroundColor(.gray)

                TextField("Email", text: $email)
                    .textFieldStyle(.roundedBorder)
                    .keyboardType(.emailAddress)

                SecureField("Password", text: $password)
                    .textFieldStyle(.roundedBorder)

                Button(action: login) {
                    Text("Login")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)

                NavigationLink(isActive: $navigateToDashboard) {
                    DashboardView()
                } label: {
                    EmptyView()
                }
            }
            .padding()
            .alert(isPresented: $showError) {
                Alert(title: Text("Error"), message: Text(errorMessage), dismissButton: .default(Text("OK")))
            }
        }
    }

    private func login() {
        Task {
            let result = try? await auth.login(credentials: LoginCredentials(email: email, password: password))
            if let success = result as? AuthResultSuccess {
                navigateToDashboard = true
            } else {
                showError = true
                errorMessage = "Unable to authenticate"
            }
        }
    }
}
