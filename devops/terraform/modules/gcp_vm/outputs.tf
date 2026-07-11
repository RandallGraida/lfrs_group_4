output "private_ip" {
  description = "Private IP address for the Compose VM."
  value       = google_compute_instance.app.network_interface[0].network_ip
}

output "ssh_command" {
  description = "SSH command for the default Ubuntu image user through IAP."
  value       = "gcloud compute ssh ${var.ssh_username}@${google_compute_instance.app.name} --project=${var.project_id} --zone=${var.zone} --tunnel-through-iap --ssh-key-file=${local.ssh_private_key_file}"
}

output "ansible_inventory" {
  description = "Inventory content for devops/ansible/inventory.ini."
  value       = <<-EOT
    [lfrs]
    lfrs-app ansible_host=${google_compute_instance.app.name} ansible_user=${var.ssh_username} ansible_ssh_common_args='-o ProxyCommand="gcloud compute start-iap-tunnel %h 22 --listen-on-stdin --project ${var.project_id} --zone ${var.zone}"'
  EOT
}

output "network_name" {
  description = "Created VPC network name."
  value       = google_compute_network.main.name
}

output "subnetwork_name" {
  description = "Created subnet name."
  value       = google_compute_subnetwork.private.name
}
