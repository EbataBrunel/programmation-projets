
import { Injectable, NgZone, OnDestroy } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class CustomerIdleTimeoutService implements OnDestroy {

  private timer: ReturnType<typeof setTimeout> | undefined;
  private logoutCallback?: () => void;
  private readonly idleTime = 15 * 60 * 1000;
  private watching = false;

  private readonly events = [
    'mousemove',
    'mousedown',
    'keydown',
    'scroll',
    'touchstart',
    'click'
  ];

  constructor(private ngZone: NgZone) {}

  startWatching(logoutCallback: () => void): void {
    this.stopWatching();

    this.logoutCallback = logoutCallback;
    this.watching = true;

    this.ngZone.runOutsideAngular(() => {
      this.events.forEach(event => {
        window.addEventListener(event, this.onActivity, {
          passive: true
        });
      });

      this.resetTimer();
    });
  }

  private onActivity = (): void => {
    if (this.watching) {
      this.resetTimer();
    }
  };

  private resetTimer(): void {
    if (this.timer !== undefined) {
      clearTimeout(this.timer);
    }

    this.timer = setTimeout(() => {
      const callback = this.logoutCallback;

      this.ngZone.run(() => {
        this.stopWatching();
        callback?.();
      });
    }, this.idleTime);
  }

  stopWatching(): void {
    this.watching = false;

    if (this.timer !== undefined) {
      clearTimeout(this.timer);
      this.timer = undefined;
    }

    this.events.forEach(event => {
      window.removeEventListener(event, this.onActivity);
    });

    this.logoutCallback = undefined;
  }

  ngOnDestroy(): void {
    this.stopWatching();
  }
}
