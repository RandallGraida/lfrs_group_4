module "gcp_vm" {
  source = "../../modules/gcp_vm"

  project_id                = var.project_id
  project_name              = var.project_name
  region                    = var.region
  zone                      = var.zone
  network_name              = var.network_name
  subnetwork_name           = var.subnetwork_name
  private_subnet_cidr_block = var.private_subnet_cidr_block
  instance_name             = var.instance_name
  machine_type              = var.machine_type
  instance_network_tag      = var.instance_network_tag
  boot_disk_size_gb         = var.boot_disk_size_gb
  boot_disk_type            = var.boot_disk_type
  ubuntu_image_family       = var.ubuntu_image_family
  ubuntu_image_project      = var.ubuntu_image_project
  ssh_username              = var.ssh_username
  ssh_public_key            = var.ssh_public_key
}

# ──────────────────────────────────────────────────────────────────
# State Migration: Move resource addresses from root to module namespace
# ──────────────────────────────────────────────────────────────────

moved {
  from = google_compute_network.main
  to   = module.gcp_vm.google_compute_network.main
}

moved {
  from = google_compute_subnetwork.private
  to   = module.gcp_vm.google_compute_subnetwork.private
}

moved {
  from = google_compute_firewall.ssh
  to   = module.gcp_vm.google_compute_firewall.ssh
}

moved {
  from = google_compute_router.nat
  to   = module.gcp_vm.google_compute_router.nat
}

moved {
  from = google_compute_router_nat.nat
  to   = module.gcp_vm.google_compute_router_nat.nat
}

moved {
  from = google_compute_instance.app
  to   = module.gcp_vm.google_compute_instance.app
}
