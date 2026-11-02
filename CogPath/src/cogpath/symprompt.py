"""Compatibility imports; implementation lives in :mod:`cogpath.baselines.symprompt`."""

from .baselines.symprompt import SymPrompt, generate_paths, MAX_TESTS_PER_RUN

__all__ = ['SymPrompt', 'generate_paths', 'MAX_TESTS_PER_RUN']
