import { Component, computed, inject } from "@angular/core";
import { RouterLink, RouterLinkActive, RouterOutlet } from "@angular/router";
import { CommonModule } from "@angular/common";
import { AuthService } from "./core/services/auth.service";

@Component({
  selector: "app-root",
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss'],
})

export class AppComponent {
  private auth = inject(AuthService);
  currentYear = new Date().getFullYear();

  user = computed(() => this.auth.user());
  isAuth = computed(() => !!this.auth.user());
  isProveedor = computed(
    () => this.auth.hasRole("PROVEEDOR") || this.auth.hasRole("ADMIN"),
  );
  isAdmin = computed(() => this.auth.hasRole("ADMIN"));

  logout() {
    this.auth.logout();
  }
}