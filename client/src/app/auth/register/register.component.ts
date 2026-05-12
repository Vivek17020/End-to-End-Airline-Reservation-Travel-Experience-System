import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.scss']
})
export class RegisterComponent {
  registerForm: FormGroup;
  submitted = false;
  showError = false;
  errorMessage = '';
  showSuccess = false;
  successMessage = '';

  constructor(private fb: FormBuilder, private authService: AuthService, private router: Router) {
    this.registerForm = this.fb.group({
      username: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required],
      contactNumber: [''],
      role: ['PASSENGER', Validators.required]
    });
  }

  onSubmit(): void {
    this.submitted = true;
    if (this.registerForm.invalid) {
      return;
    }
    this.authService.register(this.registerForm.value).subscribe({
      next: (response) => {
        this.showSuccess = true;
        this.successMessage = `User ${response.username} registered successfully.`;
        this.router.navigate(['/login']);
      },
      error: (err) => {
        this.showError = true;
        this.errorMessage = err?.error?.message || 'Registration failed';
      }
    });
  }
}
