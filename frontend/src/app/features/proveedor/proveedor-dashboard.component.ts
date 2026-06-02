import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductService } from '../../core/services/product.service';
import { OrderService } from '../../core/services/order.service';
import { OrderRequest, OrderStatus, ProductDefinition, ProductItem } from '../../core/models/models';

@Component({
  selector: 'app-proveedor-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './proveedor-dashboard.component.html',
  styleUrls: ['./proveedor-dashboard.component.scss']
})

export class ProveedorDashboardComponent implements OnInit {
  private products = inject(ProductService);
  private ordersSvc = inject(OrderService);

  tab = signal<'items' | 'defs' | 'orders'>('items');
  defs = signal<ProductDefinition[]>([]);
  items = signal<ProductItem[]>([]);
  orders = signal<OrderRequest[]>([]);

  editingDef = signal<ProductDefinition | null>(null);
  editingItem = signal<ProductItem | null>(null);

  defForm: Partial<ProductDefinition> = this.blankDef();
  itemForm: { definitionId: number | null; price: number; stock: number; batch?: string; expirationDate?: string; } = this.blankItem();

  ngOnInit() { this.reloadAll(); }

  reloadAll() {
    this.products.listMyDefinitions().subscribe(d => this.defs.set(d));
    this.products.listMyItems().subscribe(i => this.items.set(i));
    this.ordersSvc.list().subscribe(o => this.orders.set(o));
  }

  saveDef() {
    if (this.editingDef()) {
      this.products.updateDefinition(this.editingDef()!.id, this.defForm).subscribe(() => {
        this.resetDefForm(); this.reloadAll();
      });
    } else {
      this.products.createDefinition(this.defForm).subscribe(() => {
        this.resetDefForm(); this.reloadAll();
      });
    }
  }

  editDef(d: ProductDefinition) { this.editingDef.set(d); this.defForm = { ...d }; }
  deleteDef(id: number) { this.products.deleteDefinition(id).subscribe(() => this.reloadAll()); }
  resetDefForm() { this.editingDef.set(null); this.defForm = this.blankDef(); }

  saveItem() {
    const payload = { ...this.itemForm } as { definitionId: number; price: number; stock: number; batch?: string; expirationDate?: string; };
    if (this.editingItem()) {
      this.products.updateItem(this.editingItem()!.id, payload).subscribe(() => { this.resetItemForm(); this.reloadAll(); });
    } else {
      this.products.createItem(payload).subscribe(() => { this.resetItemForm(); this.reloadAll(); });
    }
  }

  editItem(i: ProductItem) {
    this.editingItem.set(i);
    this.itemForm = {
      definitionId: i.definitionId, price: i.price, stock: i.stock,
      batch: i.batch, expirationDate: i.expirationDate
    };
  }

  deleteItem(id: number) { this.products.deleteItem(id).subscribe(() => this.reloadAll()); }
  resetItemForm() { this.editingItem.set(null); this.itemForm = this.blankItem(); }

  advance(order: OrderRequest, next: OrderStatus) {
    if (!next || next === order.status) return;
    this.ordersSvc.changeStatus(order.id, next).subscribe(() => this.reloadAll());
  }

  nextStatuses(s: OrderStatus): OrderStatus[] {
    switch (s) {
      case 'PENDIENTE':  return ['EN_PROCESO', 'CANCELADO'];
      case 'EN_PROCESO': return ['CONTACTADO', 'CANCELADO'];
      case 'CONTACTADO': return ['CERRADO', 'CANCELADO'];
      default: return [];
    }
  }

  private blankDef(): Partial<ProductDefinition> {
    return { name: '', category: '', description: '', suggestedPrice: 0, imageUrl: '', visible: true };
  }

  private blankItem() {
    return { definitionId: null as number | null, price: 0, stock: 0, batch: '', expirationDate: '' };
  }
}