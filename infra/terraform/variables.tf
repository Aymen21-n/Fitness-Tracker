variable "location" {
  description = "Azure region for the fitness resources."
  type        = string
  default     = "spaincentral"
}

variable "admin_cidr" {
  description = "CIDR allowed to connect to SSH and the Kubernetes API."
  type        = string
}

variable "vm_size" {
  description = "Azure VM size."
  type        = string
  default     = "Standard_B2as_v2"
}

variable "ssh_public_key_path" {
  description = "Path to the SSH public key used for Linux VM authentication."
  type        = string
  default     = "~/.ssh/fitness_azure.pub"
}

variable "vnet_address_space" {
  description = "Address space for the virtual network."
  type        = list(string)
  default     = ["10.20.0.0/16"]
}

variable "subnet_address_prefixes" {
  description = "Address prefixes for the VM subnet."
  type        = list(string)
  default     = ["10.20.1.0/24"]
}
