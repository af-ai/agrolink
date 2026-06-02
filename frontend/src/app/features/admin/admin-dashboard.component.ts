import { Component, OnInit, inject, signal } from "@angular/core";
import { CommonModule } from "@angular/common";
import { OrderService } from "../../core/services/order.service";
import { OrderRequest } from "../../core/models/models";

@Component({
  selector: "app-admin-dashboard",
  standalone: true,
  imports: [CommonModule],
  templateUrl: "./admin-dashboard.component.html",
  styleUrls: ["./admin-dashboard.component.scss"],
})
export class AdminDashboardComponent implements OnInit {
  private ordersSvc = inject(OrderService);
  orders = signal<OrderRequest[]>([]);

  ngOnInit() {
    this.ordersSvc.list().subscribe((d) => this.orders.set(d));
  }

  countBy(status: string): number {
    return this.orders().filter((o) => o.status === status).length;
  }
}
