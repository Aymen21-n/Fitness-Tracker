Set-Location (Split-Path $PSScriptRoot -Parent)
function Check($step) { if ($LASTEXITCODE -ne 0) { throw "Echec : $step" } }

$env:ARM_SUBSCRIPTION_ID = az account show --query id -o tsv
Check "az account"
$env:TF_VAR_admin_cidr = "$(Invoke-RestMethod https://api.ipify.org)/32"

terraform "-chdir=infra/terraform" init -input=false
Check "terraform init"
terraform "-chdir=infra/terraform" destroy -auto-approve -input=false
Check "terraform destroy"
terraform "-chdir=infra/terraform" apply -auto-approve -input=false
Check "terraform apply"
$ip = terraform "-chdir=infra/terraform" output -raw public_ip_address
Check "terraform output"

Start-Sleep 60
$repo = (Get-Location).Path
$wslRepo = "/mnt/" + $repo.Substring(0,1).ToLower() + $repo.Substring(2).Replace('\','/')
wsl -d Ubuntu -e bash -c "cd $wslRepo; ssh-keygen -R $ip; ANSIBLE_HOST_KEY_CHECKING=False ansible-playbook -i $ip, -u azureuser --private-key ~/.ssh/fitness_azure infra/ansible/playbook.yml"
Check "ansible"

wsl -d Ubuntu -e bash -c "cat ~/.kube/fitness-azure.yaml" | Set-Content "$HOME\.kube\fitness-azure.yaml"
$env:KUBECONFIG = "$HOME\.kube\fitness-azure.yaml"

foreach ($e in "recette","prod") {
  $ns = "fitness-$e"
  kubectl create namespace $ns --save-config
  Check "namespace $ns"
  kubectl create secret generic fitness-db -n $ns "--from-literal=MYSQL_PASSWORD=$([guid]::NewGuid().ToString('N'))" "--from-literal=MYSQL_ROOT_PASSWORD=$([guid]::NewGuid().ToString('N'))"
  Check "secret $ns"
  kubectl kustomize "k8s/overlays/$e" | ForEach-Object { $_ -replace '\d+\.\d+\.\d+\.\d+\.nip\.io', "$ip.nip.io" } | kubectl apply -f -
  Check "apply $ns"
  kubectl rollout status deployment/fitness-app -n $ns --timeout=400s
  Check "rollout $ns"
}

Start-Sleep 20
foreach ($e in "recette","prod") {
  "http://$e.$ip.nip.io/login"
  curl.exe -sS -I --max-time 20 "http://$e.$ip.nip.io/login"
}
