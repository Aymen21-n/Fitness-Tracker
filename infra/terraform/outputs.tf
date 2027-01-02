output "public_ip_address" {
  description = "Public IPv4 address of the fitness VM."
  value       = module.network.public_ip_address
}

output "ssh_command" {
  description = "Command to connect to the fitness VM over SSH."
  value       = "ssh -i ${trimsuffix(pathexpand(var.ssh_public_key_path), ".pub")} azureuser@${module.network.public_ip_address}"
}
