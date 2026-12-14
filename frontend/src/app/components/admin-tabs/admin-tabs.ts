import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-admin-tabs',
  imports: [RouterLink, RouterLinkActive],
  template: `
    <nav class="admin-tabs" aria-label="Administrare">
      <a routerLink="/admin/content" routerLinkActive="active">Conținut</a>
      <a routerLink="/admin/api-usage" routerLinkActive="active">Consum API</a>
    </nav>
  `,
  styles: `
    .admin-tabs {
      display: flex;
      gap: 0.4rem;
    }

    a {
      border: 1px solid var(--border);
      border-radius: 999px;
      padding: 0.45rem 0.85rem;
      color: var(--muted);
      font-size: 0.85rem;
      font-weight: 650;
    }

    a.active,
    a:hover {
      border-color: var(--accent);
      color: var(--text);
    }
  `,
})
export class AdminTabs {}
