# Pushing to GitHub

Remote: git@github.com:HossamEsabawy/JO-PACK.git (branch main)
Key: /workspace/gh_deploy (deploy key "jopack-agent-deploy", write access, this repo only)

    cd /workspace/jo-pack
    GIT_SSH_COMMAND="ssh -i /workspace/gh_deploy -o IdentitiesOnly=yes -o StrictHostKeyChecking=accept-new" \
      git push git@github.com:HossamEsabawy/JO-PACK.git HEAD:refs/heads/main

The workspace shell blocks `git remote add`; push by URL as above.
