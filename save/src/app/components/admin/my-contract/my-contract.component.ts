import { Component } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { Contract } from 'src/app/core/models/Contract';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { ContractService } from 'src/app/services/contract/contract.service';
import { SettingService } from 'src/app/services/setting/setting.service';

@Component({
  selector: 'app-my-contract',
  templateUrl: './my-contract.component.html',
  styleUrls: ['./my-contract.component.css']
})
export class MyContractComponent {

  contracts: Contract[] = [];

  error: string = '';

  setting$ = this.settingService.setting$;
  currentUser$ = this.authService.currentUser$;

  constructor(
    private titleService: Title,
    private settingService: SettingService,
    private contractService: ContractService,
    private authService: AuthService
  ){
    this.settingService.setting$.subscribe(setting => {
        if (setting?.nameApp) {
              this.titleService.setTitle(`Mes contracts | ${setting.nameApp}`);
        }
    });
  }

  ngOnInit(): void {
    this.fetchContracts();
  }

  fetchContracts(): void {

    this.currentUser$.subscribe({
      next: (user) => {
        this.contractService.getContractsByUser(user?.publicId!).subscribe({
          next: (data) => {
            this.contracts = data;
          },
          error: err => this.error = err.message
        });
      },
      error: err => this.error = err.message
    });

  }

  downloadPdf(contractPublicId: string) {

    this.contractService.downloadPdfContract(contractPublicId).subscribe(blob => {

      const url = window.URL.createObjectURL(blob);

      const a = document.createElement('a');

      a.href = url;

      a.download = 'contract.pdf';

      a.click();

      window.URL.revokeObjectURL(url);

    });

  }
}
