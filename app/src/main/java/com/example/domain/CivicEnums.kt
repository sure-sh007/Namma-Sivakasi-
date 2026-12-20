package com.example.domain

enum class UserRole(val label: String) {
  CITIZEN("Citizen"),
  ADMIN("Administrator"),
  STAFF("Department Staff"),
}

enum class ComplaintCategory(
  val label: String,
  val shortLabel: String,
  val suggestedDepartmentId: String,
  val departmentNote: String,
) {
  ROAD_DAMAGE(
    label = "Road Damage",
    shortLabel = "Roads",
    suggestedDepartmentId = "road_department",
    departmentNote = "Road maintenance & engineering",
  ),
  WATER_SUPPLY(
    label = "Water Supply",
    shortLabel = "Water",
    suggestedDepartmentId = "water_department",
    departmentNote = "Municipal water supply",
  ),
  GARBAGE(
    label = "Garbage",
    shortLabel = "Garbage",
    suggestedDepartmentId = "sanitation_department",
    departmentNote = "Sanitation & solid waste",
  ),
  DRAINAGE(
    label = "Drainage",
    shortLabel = "Drainage",
    suggestedDepartmentId = "drainage_department",
    departmentNote = "Drainage & public health",
  ),
  STREETLIGHT(
    label = "Streetlight",
    shortLabel = "Streetlights",
    suggestedDepartmentId = "electrical_department",
    departmentNote = "Streetlight & electrical maintenance",
  ),
  PUBLIC_PARK(
    label = "Public Park",
    shortLabel = "Parks",
    suggestedDepartmentId = "parks_department",
    departmentNote = "Parks & public spaces",
  ),
  OTHER(
    label = "Other",
    shortLabel = "Other",
    suggestedDepartmentId = "admin_review",
    departmentNote = "Admin identifies the correct department",
  ),
}

enum class ComplaintStatus(val label: String, val description: String) {
  SUBMITTED("Submitted", "Received from citizen; waiting for admin review."),
  UNDER_REVIEW("Under Review", "Admin is verifying details and destination department."),
  ASSIGNED("Assigned", "Department and staff account assigned."),
  IN_PROGRESS("In Progress", "Department staff accepted and started work."),
  ON_HOLD("On Hold", "Work paused; reason recorded."),
  AWAITING_VERIFICATION("Awaiting Verification", "Staff submitted completion evidence."),
  RESOLVED("Resolved", "Admin verified completion and closed the complaint."),
  REJECTED("Rejected", "Admin rejected with a visible reason."),
  REOPENED("Reopened", "Admin accepted a request for further work."),
}

enum class ComplaintPriority(val label: String) {
  LOW("Low"),
  MEDIUM("Medium"),
  HIGH("High"),
  URGENT("Urgent"),
}
