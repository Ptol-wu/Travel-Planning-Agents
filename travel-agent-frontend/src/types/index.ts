export interface TravelPlanRequest {
  departure: string
  destination: string
  budget: number
  durationDays: number
  travelDate: string
}

export interface TransportationOption {
  id: string
  type: string
  route: string
  departureTime: string
  arrivalTime: string
  duration: string
  price: number
  provider: string
  rating: number
}

export interface HotelOption {
  id: string
  name: string
  starRating: number
  location: string
  pricePerNight: number
  amenities: string[]
  rating: number
  reviewCount: number
}

export interface ActivityItem {
  name: string
  description: string
  startTime: string
  endTime: string
  location: string
  cost: number
  type: string
}

export interface DailyActivityPlan {
  day: number
  date: string
  theme: string
  activities: ActivityItem[]
  totalCost: number
}

export interface DestinationAnalysisReport {
  destinationName: string
  overview: string
  bestTravelSeason: string
  mustVisitAttractions: string[]
  recommendedActivities: string[]
  weatherForecast: string
  culturalNotes: string[]
  safetyTips: string[]
  averageDailyBudget: number
}

export interface BudgetAllocation {
  transportation: number
  accommodation: number
  activities: number
  food: number
  miscellaneous: number
}

export interface TravelPlanStrategy {
  transportationPreference: string
  hotelPreference: string
  activityPreference: string
  dailyBudgetAllocation: BudgetAllocation
  itineraryOverview: string
  specialConsiderations: string[]
}

export interface BudgetBreakdown {
  transportation: number
  accommodation: number
  activities: number
  food: number
  miscellaneous: number
}

export interface BudgetValidationResult {
  passed: boolean
  totalCost: number
  budget: number
  overBudgetPercentage: number
  breakdown: BudgetBreakdown
  recommendation: string
}

export interface TravelPlanResult {
  requestId: string
  destinationAnalysis: DestinationAnalysisReport
  strategy: TravelPlanStrategy
  transportationOptions: TransportationOption[]
  hotelOption: HotelOption | null
  dailyItinerary: DailyActivityPlan[]
  budgetValidation: BudgetValidationResult
  replanCount: number
  executionTimeMs: number
}

export interface ProgressMessage {
  requestId: string
  stage: string
  agentName: string
  status: string
  message: string
  progress: number
  timestamp: number
}

export interface RegisterRequest {
  username: string
  password: string
  email: string
  nickname?: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface UserInfo {
  id: number
  username: string
  email: string
  nickname: string
  avatarUrl: string
  role: string
  createdAt: string
}

export interface LoginResponse {
  token: string
  tokenType: string
  expiresIn: number
  user: UserInfo
}

export interface TravelPlanHistory {
  id: number
  destination: string
  departure: string
  travelDate: string
  durationDays: number
  budget: number
  totalCost: number
  status: 'COMPLETED' | 'FAILED' | 'PROCESSING'
  executionTimeMs: number
  createdAt: string
}
