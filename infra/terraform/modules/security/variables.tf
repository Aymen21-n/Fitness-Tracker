variable "resource_group_name" {
  type = string
}

variable "location" {
  type = string
}

variable "subnet_id" {
  type = string
}

variable "admin_cidr" {
  description = "CIDR allowed to connect to SSH and the Kubernetes API."
  type        = string
}
