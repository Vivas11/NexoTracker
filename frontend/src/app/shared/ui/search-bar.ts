import { booleanAttribute, ChangeDetectionStrategy, Component, input, output, signal } from '@angular/core';
import { SERVERS } from '../lol/servers';
import { Button } from './button';
import { Icon } from './icon';

/** Riot ID (`Name#TAG`) + server + submit. */
@Component({
  selector: 'app-search-bar',
  imports: [Button, Icon],
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { class: 'block' },
  template: `
    <form
      class="flex items-center rounded-lg border border-app-accent bg-app-surface p-1.5"
      [class]="compact() ? 'h-10 w-64' : 'min-h-16 w-full max-w-3xl'"
      (submit)="submit($event)"
    >
      <app-icon name="search" iconClass="ml-3 size-5 shrink-0 text-app-muted" />
      <input
        #riotId
        name="riotId"
        aria-label="Riot ID"
        [value]="value()"
        (input)="value.set(riotId.value)"
        placeholder="Nombre#TAG"
        autocomplete="off"
        class="min-w-0 flex-1 bg-transparent px-3 text-sm text-app-text outline-none placeholder:text-app-subtle"
      />
      <select
        #serverSelect
        aria-label="Servidor"
        (change)="serverChange.emit(serverSelect.value)"
        class="h-9 border-0 border-l border-app-border bg-transparent px-3 text-[10px] font-bold text-app-muted outline-none"
      >
        @for (code of servers; track code) {
          <option class="bg-app-surface" [value]="code" [selected]="code === server()">{{ code }}</option>
        }
      </select>
      @if (!compact()) {
        <button appButton type="submit">Buscar</button>
      }
    </form>
  `,
})
export class SearchBar {
  readonly server = input.required<string>();
  readonly compact = input(false, { transform: booleanAttribute });
  readonly serverChange = output<string>();
  /** Emits the typed Riot ID (may lack the tag). */
  readonly search = output<string>();

  protected readonly servers = SERVERS;
  protected readonly value = signal('');

  protected submit(event: Event): void {
    event.preventDefault();
    if (this.value().trim()) {
      this.search.emit(this.value());
    }
  }
}
