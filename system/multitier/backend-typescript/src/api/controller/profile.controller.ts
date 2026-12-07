import { Body, Controller, Get, Put } from '@nestjs/common';
import { ProfileService } from '../../core/services/profile.service';
import { UpdateProfileRequest } from '../../core/dtos/update-profile-request.dto';
import { ViewProfileResponse } from '../../core/dtos/view-profile-response.dto';
import { PUBLIC_USER } from '../../core/current-user';

@Controller('api/account/profile')
export class ProfileController {
  constructor(private readonly profileService: ProfileService) {}

  @Get()
  async viewProfile(): Promise<ViewProfileResponse> {
    return this.profileService.viewProfile(PUBLIC_USER);
  }

  @Put()
  async updateProfile(
    @Body() request: UpdateProfileRequest,
  ): Promise<ViewProfileResponse> {
    return this.profileService.updateProfile(request, PUBLIC_USER);
  }
}
