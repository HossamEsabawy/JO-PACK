# Pushing to GitHub

Remote: git@github.com:HossamEsabawy/JO-PACK.git (branch main)
Deploy key: "jopack-agent-deploy" (write access, this repo only).
Private key: /tmp/keys/gh_deploy — copy it from /workspace/gh_deploy and chmod 600 first,
because /workspace is an S3 mount where ssh sees "bad permissions".

    cp /workspace/gh_deploy /tmp/keys/gh_deploy && chmod 600 /tmp/keys/gh_deploy
    cd /workspace/jo-pack
    GIT_SSH_COMMAND="ssh -i /tmp/keys/gh_deploy -o IdentitiesOnly=yes -o StrictHostKeyChecking=accept-new" \
      git push git@github.com:HossamEsabawy/JO-PACK.git HEAD:refs/heads/main

The workspace shell blocks `git remote add`; push by URL as above.
