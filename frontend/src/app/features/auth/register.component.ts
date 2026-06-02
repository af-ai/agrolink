import { Component, inject, signal } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { Router, RouterLink } from "@angular/router";
import { AuthService } from "../../core/services/auth.service";
import { RoleName } from "../../core/models/models";

@Component({
  selector: "app-register",
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: "./register.component.html",
  styleUrls: ["./register.component.scss"],
})
export class RegisterComponent {
  private auth = inject(AuthService);
  private router = inject(Router);

  fullName = "";
  email = "";
  password = "";
  phone = "";
  businessName = "";
  role: RoleName = "AGRICULTOR";

  loading = signal(false);
  error = signal<string | null>(null);

  submit() {
    this.loading.set(true);
    this.error.set(null);
    this.auth
      .register({
        fullName: this.fullName,
        email: this.email,
        password: this.password,
        phone: this.phone || undefined,
        businessName: this.businessName || undefined,
        role: this.role,
      })
      .subscribe({
        next: () => {
          this.loading.set(false);
          this.router.navigateByUrl("/");
        },
        error: (e) => {
          this.loading.set(false);
          this.error.set(e?.error?.message ?? "No se pudo crear la cuenta");
        },
      });
  }
}
