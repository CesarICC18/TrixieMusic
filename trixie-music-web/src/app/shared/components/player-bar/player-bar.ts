import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PlayerService } from '../../../core/services/player';

@Component({
  selector: 'app-player-bar',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './player-bar.html',
  styleUrl: './player-bar.css'
})
export class PlayerBar {
  readonly player = inject(PlayerService);
}