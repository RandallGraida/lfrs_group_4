locals {
  labels = {
    project     = var.project_name
    component   = "lfrs"
    managed_by  = "terraform"
    runtime     = "compose"
    environment = "free-tier"
  }

  ssh_authorized_key   = "${var.ssh_username}:${var.ssh_public_key}"
  iap_ssh_source_range = "35.235.240.0/20"
  ssh_private_key_file = pathexpand("~/.ssh/lfrs-gcp")
}

data "google_compute_image" "ubuntu" {
  family  = var.ubuntu_image_family
  project = var.ubuntu_image_project
}

resource "google_compute_network" "main" {
  name                    = var.network_name
  auto_create_subnetworks = false
  routing_mode            = "REGIONAL"
  # Preserve the legacy description so this migration cannot replace the live VPC.
  description             = "${var.project_name} VPC for the K3s backend VM"
}

resource "google_compute_subnetwork" "private" {
  name                     = var.subnetwork_name
  region                   = var.region
  network                  = google_compute_network.main.id
  ip_cidr_range            = var.private_subnet_cidr_block
  private_ip_google_access = true
  # Preserve the legacy description so this migration cannot replace the live subnet.
  description              = "${var.project_name} private subnet for the K3s backend VM"
}

resource "google_compute_firewall" "ssh" {
  name          = "${var.project_name}-allow-ssh"
  network       = google_compute_network.main.id
  description   = "Allow SSH from Google IAP TCP forwarding"
  direction     = "INGRESS"
  source_ranges = [local.iap_ssh_source_range]
  target_tags   = [var.instance_network_tag]

  allow {
    protocol = "tcp"
    ports    = ["22"]
  }
}

resource "google_compute_router" "nat" {
  name    = "${var.project_name}-router"
  network = google_compute_network.main.id
  region  = var.region

  description = "${var.project_name} Cloud NAT router for private VM egress"
}

resource "google_compute_router_nat" "nat" {
  name                               = "${var.project_name}-nat"
  router                             = google_compute_router.nat.name
  region                             = var.region
  nat_ip_allocate_option             = "AUTO_ONLY"
  source_subnetwork_ip_ranges_to_nat = "LIST_OF_SUBNETWORKS"
  min_ports_per_vm                   = 64

  log_config {
    enable = true
    filter = "ERRORS_ONLY"
  }

  subnetwork {
    name                    = google_compute_subnetwork.private.self_link
    source_ip_ranges_to_nat = ["ALL_IP_RANGES"]
  }
}

moved {
  from = google_compute_instance.k3s
  to   = google_compute_instance.app
}

resource "google_compute_instance" "app" {
  name                      = var.instance_name
  zone                      = var.zone
  machine_type              = var.machine_type
  tags                      = [var.instance_network_tag]
  labels                    = local.labels
  allow_stopping_for_update = true
  description               = "${var.project_name} single-node K3s VM"

  boot_disk {
    initialize_params {
      image = data.google_compute_image.ubuntu.self_link
      size  = var.boot_disk_size_gb
      type  = var.boot_disk_type
    }
  }

  network_interface {
    subnetwork = google_compute_subnetwork.private.id
  }

  metadata = {
    ssh-keys = local.ssh_authorized_key
  }
}
