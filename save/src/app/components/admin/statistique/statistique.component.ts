import { Component } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { Chart } from 'chart.js/auto'; // Installer npm install chart.js à la racine du projet
import { ClosedCount } from 'src/app/core/models/ClosedCount';
import { GenderCount } from 'src/app/core/models/GenderCount';
import { MonthlyCardStatistics } from 'src/app/core/models/MonthlyCardStatistics';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { CardService } from 'src/app/services/card/card.service';
import { CustomerService } from 'src/app/services/customer/customer.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { UserProfileService } from 'src/app/services/user-profile/user-profile.service';

@Component({
  selector: 'app-statistique',
  templateUrl: './statistique.component.html',
  styleUrls: ['./statistique.component.css']
})
export class StatistiqueComponent {
  pieChart!: Chart;
  pieChartGenderCustomer!: Chart;
  closedCardChart!: Chart;
  monthlyChart!: Chart;


  currentYear = new Date().getFullYear();
  selectedYear = this.currentYear;

  // Année actuelle et les 9 années précédentes
  years: number[] = Array.from(
    { length: 10 },
    (_, index) => this.currentYear - index
  );

  monthlyStatistics: MonthlyCardStatistics[] = [];
  genderCounts: GenderCount[] = [];
  customerGenderCounts: GenderCount[] = [];
  closedCount: ClosedCount[] = [];

  setting$ = this.settingService.setting$;
  isAdmin$ = this.authService.isAdmin$;
  isSupAdmin$ = this.authService.isSupAdmin$

  constructor(
    private titleService: Title,
    private settingService: SettingService,
    private profileService: UserProfileService,
    private customerService: CustomerService,
    private cardService: CardService,
    private authService: AuthService
  ) {
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`Statistiques | ${setting.nameApp}`);
      }
    });
  }

  ngOnInit(): void {
    this.loadGenderCount();
    this.loadCustomerGenderCount();
    this.loadClosedCount();

    this.loadMonthlyStatistics(this.selectedYear);
  }

  loadGenderCount(): void {
    this.profileService.countProfilesByGender().subscribe({
      next: (data) => {
        this.genderCounts = data;

        console.log(
          'Nombre de profils par sexe :',
          this.genderCounts
        );

        this.createPieChart();
      },
      error: (err) => {
        console.error(
          'Erreur lors du chargement des statistiques :',
          err
        );
      }
    });
  }

  loadCustomerGenderCount(): void {
    this.customerService.countCustomersByGender().subscribe({
      next: (data) => {
        this.customerGenderCounts = data;

        console.log(
          'Nombre de clients par sexe :',
          this.customerGenderCounts
        );

        this.createPieChartGenderCustomer();
      },
      error: (err) => {
        console.error(
          'Erreur lors du chargement des statistiques :',
          err
        );
      }
    });
  }

  loadClosedCount(): void {
    this.cardService.getCountCardsByClosed().subscribe({
      next: (data) => {
        this.closedCount = data;

        console.log(
          'Nombre de carte cloturé :',
          this.closedCount
        );

        this.createCardClosedChart();
      },
      error: (err) => {
        console.error(
          'Erreur lors du chargement des contributions :',
          err
        );
      }
    });
  }

  loadMonthlyStatistics(year: number): void {
  this.cardService.getMonthlyStatistics(year).subscribe({
    next: (data) => {
      this.monthlyStatistics = data;
      this.createMonthlyChart();
    },
    error: (err) => {
      console.error(
        'Erreur lors du chargement des statistiques mensuelles :',
        err
      );
    }
  });
}

onYearChange(event: Event): void {
  const year = Number(
    (event.target as HTMLSelectElement).value
  );

  this.selectedYear = year;
  this.loadMonthlyStatistics(year);
}

createMonthlyChart(): void {
  const canvas = document.getElementById(
    'monthlyChart'
  ) as HTMLCanvasElement;

  if (!canvas) {
    console.error('Canvas monthlyChart introuvable');
    return;
  }

  if (this.monthlyChart) {
    this.monthlyChart.destroy();
  }

  const monthNames = [
    'Janvier', 'Février', 'Mars', 'Avril',
    'Mai', 'Juin', 'Juillet', 'Août',
    'Septembre', 'Octobre', 'Novembre', 'Décembre'
  ];

  // Préparer les 12 mois, même sans données
  const statisticsByMonth = new Map(
    this.monthlyStatistics.map(item => [item.month, item])
  );

  const amountData = monthNames.map((_, index) =>
    statisticsByMonth.get(index + 1)?.amountTotal ?? 0
  );

  const withdrawnData = monthNames.map((_, index) =>
    statisticsByMonth.get(index + 1)?.withdrawnTotal ?? 0
  );

  this.monthlyChart = new Chart(canvas, {
    type: 'bar',

    data: {
      labels: monthNames,

      datasets: [
        {
          label: 'Montant total',
          data: amountData,
          backgroundColor: 'rgba(54, 162, 235, 0.7)',
          borderColor: 'rgb(54, 162, 235)',
          borderWidth: 1,
          borderRadius: 4
        },
        {
          label: 'Montant retiré',
          data: withdrawnData,
          backgroundColor: 'rgba(255, 99, 132, 0.7)',
          borderColor: 'rgb(255, 99, 132)',
          borderWidth: 1,
          borderRadius: 4
        }
      ]
    },

    options: {
      responsive: true,
      maintainAspectRatio: false,

      interaction: {
        intersect: false,
        mode: 'index'
      },

      plugins: {
        legend: {
          position: 'top'
        },

        tooltip: {
          callbacks: {
            label: (context) => {
              const value = context.parsed.y ?? 0;

              return `${context.dataset.label} : ${
                new Intl.NumberFormat('fr-FR', {
                  style: 'decimal',
                  maximumFractionDigits: 2
                }).format(value)
              }`;
            }
          }
        }
      },

      scales: {
        y: {
          beginAtZero: true,
          ticks: {
            callback: (value) =>
              new Intl.NumberFormat('fr-FR', {
                notation: 'compact',
                maximumFractionDigits: 1
              }).format(Number(value))
          }
        }
      }
    }
  });
}

  createPieChart(): void {

    const canvas = document.getElementById(
      'pieChart'
    ) as HTMLCanvasElement;

    if (!canvas) {
      console.error('Canvas pieChart introuvable');
      return;
    }

    if (this.pieChart) {
      this.pieChart.destroy();
    }

    this.pieChart = new Chart(canvas, {
      type: 'doughnut',

      data: {
        labels: this.genderCounts.map(
          item => item.gender
        ),

        datasets: [
          {
            data: this.genderCounts.map(
              item => item.count
            )
          }
        ]
      },

      options: {
        responsive: true,
        maintainAspectRatio: false
      }
    });
  }

  createPieChartGenderCustomer(): void {

    const canvas = document.getElementById(
      'pieChartGenderCustomer'
    ) as HTMLCanvasElement;

    if (!canvas) {
      console.error('Canvas pieChart gender customer introuvable');
      return;
    }

    if (this.pieChartGenderCustomer) {
      this.pieChartGenderCustomer.destroy();
    }

    this.pieChartGenderCustomer = new Chart(canvas, {
      type: 'doughnut',

      data: {
        labels: this.customerGenderCounts.map(
          item => item.gender
        ),

        datasets: [
          {
            data: this.customerGenderCounts.map(
              item => item.count
            )
          }
        ]
      },

      options: {
        responsive: true,
        maintainAspectRatio: false
      }
    });
  }

 createCardClosedChart(): void {

    const canvas = document.getElementById(
      'closedCardChart'
    ) as HTMLCanvasElement;

    if (!canvas) {
      console.error('Canvas contributionsChart introuvable');
      return;
    }

    if (this.closedCardChart) {
      this.closedCardChart.destroy();
    }

    this.closedCardChart = new Chart(canvas, {
      type: 'bar',

      data: {
        labels: this.closedCount.map(
          item => item.closed ? 'Terminée' : 'En cours'
        ),

        datasets: [
          {
            label: 'Cartes',
            data: this.closedCount.map(
              item => item.count
            )
          }
        ]
      },

      options: {
        responsive: true,
        maintainAspectRatio: false,

        scales: {
          y: {
            beginAtZero: true
          }
        }
      }
    });
  }
}
