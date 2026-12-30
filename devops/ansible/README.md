# 现网 Ansible 更新发版

此流程更新已经运行的正式机。2026-12-03 只读核对确认：Debian 12、Java 17、`prsapp-admin` 与 `prsapp-api` systemd 服务、后端端口 8120/8220、现有 Nginx 预览端口 8088。后端 JAR、H5 和管理端路径见 [环境变量](inventory/group_vars/all.yml)。服务继续使用现有 `dev` Spring profile、现有配置、Nginx、证书与上传目录；Ansible 只在有新代码要发布时备份并替换这四份产物。

## 结构与工作方式

```text
inventory/production.example.yml  SSH key inventory 示例
inventory/production.yml          本机实际主机与私钥路径，Git 忽略
inventory/group_vars/all.yml      已核实的服务名、现网路径、端口与探针
playbooks/deploy.yml              首次及后续更新：备份、上传、替换、检查
playbooks/rollback.yml            从对应发版备份恢复
tasks/health.yml                  现有 API 与页面探针
scripts/build-release.sh          构建、打包并生成 SHA256SUMS
```

更新直接写入现有 JAR 路径与 `web-admin`、`web-h5` 目录。每次发布先把旧产物保存到 `/opt/prsapp/backups/ansible/<release_id>`，新产物暂存到 `/opt/prsapp/.ansible-stage/<release_id>`。无需首次接管；`/opt/prsapp/uploads` 不参与替换。

## 控制机准备

控制机需要 Ansible Core 2.14+、OpenSSH、Maven、JDK 8 或可编译 Java 8 字节码的 JDK、Node/Yarn 1、`tar` 与 `sha256sum`。现网保持 Java 17；本流程不安装软件包。

本控制机已创建专用 Ed25519 私钥 `/root/.ssh/usdt_ansible_ed25519`（权限 `0600`），其公钥已安装到正式机现有 SSH 账号。`inventory/production.yml` 使用此私钥，禁用密码认证和交互认证；已知主机密钥仍严格校验。`server.md` 只用于首次建立公钥信任，**日常 Ansible 执行不读取它**。它已加入根目录 `.gitignore`，但应继续按敏感资料保存，并在条件允许时轮换原密码。

在其他控制机使用时，按 `inventory/production.example.yml` 建立被 Git 忽略的 `inventory/production.yml`，生成独立私钥，并通过可信的现有登录方式安装公钥。首次安装公钥可使用以下命令，之后 Ansible 只使用私钥：

```bash
ssh-keygen -t ed25519 -f ~/.ssh/usdt_ansible_ed25519 -C usdt-ansible
ssh-copy-id -i ~/.ssh/usdt_ansible_ed25519.pub root@YOUR_SERVER
ssh -i ~/.ssh/usdt_ansible_ed25519 -o BatchMode=yes root@YOUR_SERVER true
```

不要复制当前控制机的私钥到仓库或其他机器。

在 `devops/ansible/` 执行只读连接检查：

```bash
ansible app -m ping
ansible-playbook playbooks/deploy.yml --syntax-check
ansible-playbook playbooks/rollback.yml --syntax-check
```

## 构建更新包

从准备发布的干净、已提交源码构建。管理端资源必须使用 `/admin/` 公共路径；API 地址对应现有 Nginx 的 `/admin-api/`、`/web-api/`，WebSocket 基址为站点域名，代码会追加 `/webSocket/` 或 `/ws/`。品牌环境值 `VUE_APP_ENV`、`VITE_APP_ENV` 应与当前站点资源目录对应；示例中的 `dev` 是仓库当前构建配置使用的品牌键，并非将服务切到开发服务器。

```bash
export VUE_APP_ENV=dev VUE_APP_PUBLIC_PATH=/admin/
export VUE_APP_BASE_API=/admin-api VUE_APP_BASE_WSS=wss://prsapp.cc
export VITE_APP_ENV=dev VITE_APP_BASE_API=/web-api VITE_APP_BASE_WSS=wss://prsapp.cc
./devops/ansible/scripts/build-release.sh 20261203-abcdef0 /absolute/path/to/artifacts
```

脚本执行 Maven 构建、管理端 lint、两个前端构建，生成两个 JAR、两个静态包、`SHA256SUMS` 和 `BUILDINFO`。前端运行时地址在构建时固化，发版前检查实际构建值与现网域名。正式机不会编译源码。

## 更新与回滚

先确认 SQL 变更已单独备份、执行和验证；本流程不执行数据库迁移。然后在 `devops/ansible/` 运行：

```bash
ansible-playbook playbooks/deploy.yml \
  -e release_id=20261203-abcdef0 \
  -e release_artifact_dir=/absolute/path/to/artifacts/20261203-abcdef0
```

Ansible 在控制机核对文件与 SHA256，先备份现网四份产物，再暂存并替换新产物，重启原有服务，验证两个 API 业务码、H5 根页面和 `/admin/`。验证失败时尝试把原产物放回原路径并重启服务。同一版本 ID 不可覆盖；备份与暂存目录保留供排障，定期清理须先确认回滚需求。

若发布后需要回滚，使用本次发布的 `release_id`，取回该次发布前备份的版本：

```bash
ansible-playbook playbooks/rollback.yml -e rollback_id=20261203-abcdef0
```

回滚只恢复应用产物。数据库结构或数据、外部回调和缓存状态要按该次变更的独立回退方案处理。发版后检查 `systemctl status prsapp-admin prsapp-api nginx`、两个页面、登录及关键只读业务路径，记录版本 ID、Git commit、操作时间与探针结果。单机重启会有短暂中断；结算与 Quartz 任务需安排维护窗口。若 Ansible 在切换中途失去连接，先检查备份目录和四个现网路径，再执行恢复。

## 上线前仍需处理的代码风险

现有 JAR 可能包含历史 profile 中的敏感配置；发版产物按敏感资料保管，清理并轮换已暴露凭据。管理端 `/getSysInfo` 是公开可访问的受限命令执行入口，应单独完成安全整改。这两项不属于 Ansible 产物切换的自动操作。
