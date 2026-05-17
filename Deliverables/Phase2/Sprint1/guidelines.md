# Guidelines
These are the guidelines for contributing to this project. Please follow these guidelines to ensure a smooth collaboration and maintain the quality and security of the codebase.

## Setup
DO NOT IGNORE THE PRE-COMMIT HOOKS! It prevents you from being dumb and committing secrets and can help on other quality and security checks s, follow these steps:
1. Clone the repository:
   ```bash
   git clone git@github.com:Departamento-de-Engenharia-Informatica/desofs2026_wed_ffs_2.git
   ```
2. Install pre-commit:
    ```bash
    # linux
    sudo apt install pre-commit
    # or 
    pip install pre-commit

    # macOS
    brew install pre-commit

    # Windows
    pip install pre-commit
    ```  
3. Install pre-commit hooks:
   ```bash
   cd to-this-repo

   # linux/macOS/windows (Git Bash)
   pre-commit install

    # Windows if the above command do not work (PowerShell)
    python -m pre_commit install
   ```

We are using pre-commit hooks for the following checks:
- **Secret detection**: Prevents committing sensitive information like API keys, passwords, etc with GitLeaks.
