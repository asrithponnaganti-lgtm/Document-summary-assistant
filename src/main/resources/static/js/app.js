// Document Summary Assistant Frontend Application Logic

let selectedFile = null;
let currentLength = 'MEDIUM';
let currentSummaryResponse = null;
const HISTORY_STORAGE_KEY = 'doc_summary_history';

document.addEventListener('DOMContentLoaded', () => {
  if (window.lucide) {
    lucide.createIcons();
  }
  setupEventListeners();
  updateHistoryBadge();
});

function setupEventListeners() {
  const dropzone = document.getElementById('dropzone');
  const fileInput = document.getElementById('fileInput');
  const removeFileBtn = document.getElementById('removeFileBtn');
  const generateBtn = document.getElementById('generateBtn');
  const toggleCustomPrompt = document.getElementById('toggleCustomPrompt');
  const customPromptContainer = document.getElementById('customPromptContainer');

  // Drag and Drop
  dropzone.addEventListener('click', (e) => {
    if (!selectedFile || e.target.closest('#removeFileBtn')) {
      fileInput.click();
    }
  });

  ['dragenter', 'dragover'].forEach(eventName => {
    dropzone.addEventListener(eventName, (e) => {
      e.preventDefault();
      e.stopPropagation();
      dropzone.classList.add('drag-active');
    }, false);
  });

  ['dragleave', 'drop'].forEach(eventName => {
    dropzone.addEventListener(eventName, (e) => {
      e.preventDefault();
      e.stopPropagation();
      dropzone.classList.remove('drag-active');
    }, false);
  });

  dropzone.addEventListener('drop', (e) => {
    const dt = e.dataTransfer;
    const files = dt.files;
    if (files.length > 0) {
      handleFileSelected(files[0]);
    }
  });

  fileInput.addEventListener('change', (e) => {
    if (fileInput.files.length > 0) {
      handleFileSelected(fileInput.files[0]);
    }
  });

  removeFileBtn.addEventListener('click', (e) => {
    e.stopPropagation();
    clearSelectedFile();
  });

  // Length buttons
  document.querySelectorAll('.length-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.length-btn').forEach(b => {
        b.classList.remove('active', 'border-2', 'border-indigo-600', 'bg-indigo-50/50', 'text-indigo-700', 'font-semibold');
        b.classList.add('border-slate-200', 'text-slate-600', 'font-medium');
      });
      btn.classList.add('active', 'border-2', 'border-indigo-600', 'bg-indigo-50/50', 'text-indigo-700', 'font-semibold');
      btn.classList.remove('border-slate-200', 'text-slate-600', 'font-medium');
      currentLength = btn.dataset.length;
      
      const descEl = document.getElementById('lengthDesc');
      if (currentLength === 'SHORT') descEl.textContent = 'Concise TL;DR (~150 words)';
      else if (currentLength === 'MEDIUM') descEl.textContent = 'Balanced (~350 words)';
      else descEl.textContent = 'In-depth breakdown (~800 words)';
    });
  });

  // Toggle custom instructions
  toggleCustomPrompt.addEventListener('click', () => {
    customPromptContainer.classList.toggle('hidden');
    const isHidden = customPromptContainer.classList.contains('hidden');
    toggleCustomPrompt.querySelector('span').textContent = isHidden ? 'Add custom instructions (optional)' : 'Hide custom instructions';
  });

  // Sample Documents
  document.querySelectorAll('.sample-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      const type = btn.dataset.sample;
      loadSampleDocument(type);
    });
  });

  // Generate button
  generateBtn.addEventListener('click', () => {
    if (selectedFile) {
      submitDocument();
    }
  });

  // Tab switching
  document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      const targetTab = btn.dataset.tab;
      
      document.querySelectorAll('.tab-btn').forEach(b => {
        b.classList.remove('active', 'text-indigo-600', 'border-b-2', 'border-indigo-600', 'font-semibold');
        b.classList.add('text-slate-500', 'border-transparent', 'font-medium');
      });

      btn.classList.add('active', 'text-indigo-600', 'border-b-2', 'border-indigo-600', 'font-semibold');
      btn.classList.remove('text-slate-500', 'border-transparent', 'font-medium');

      document.querySelectorAll('.tab-content').forEach(content => {
        content.classList.add('hidden');
        content.classList.remove('block');
      });

      const activeContent = document.getElementById(targetTab);
      if (activeContent) {
        activeContent.classList.remove('hidden');
        activeContent.classList.add('block');
      }
    });
  });

  // Copy Summary button
  document.getElementById('copySummaryBtn').addEventListener('click', () => {
    if (currentSummaryResponse && currentSummaryResponse.summaryMarkdown) {
      navigator.clipboard.writeText(currentSummaryResponse.summaryMarkdown).then(() => {
        showToast('Summary markdown copied to clipboard!');
      });
    }
  });

  // Copy Raw Text button
  document.getElementById('copyRawTextBtn').addEventListener('click', () => {
    if (currentSummaryResponse && currentSummaryResponse.extractedText) {
      navigator.clipboard.writeText(currentSummaryResponse.extractedText).then(() => {
        showToast('Extracted raw text copied to clipboard!');
      });
    }
  });

  // Export Markdown button
  document.getElementById('exportMdBtn').addEventListener('click', () => {
    if (!currentSummaryResponse) return;
    fetch('/api/documents/export/markdown', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(currentSummaryResponse)
    })
    .then(res => res.blob())
    .then(blob => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `summary-${(currentSummaryResponse.metadata?.fileName || 'doc').replace(/[^a-zA-Z0-9.-]/g, '_')}.md`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      showToast('Markdown report downloaded!');
    });
  });

  // Export JSON button
  document.getElementById('exportJsonBtn').addEventListener('click', () => {
    if (!currentSummaryResponse) return;
    fetch('/api/documents/export/json', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(currentSummaryResponse)
    })
    .then(res => res.blob())
    .then(blob => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `summary-analysis-${Date.now()}.json`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      showToast('JSON export downloaded!');
    });
  });

  // History Drawer Controls
  const historyToggleBtn = document.getElementById('historyToggleBtn');
  const historyDrawer = document.getElementById('historyDrawer');
  const closeHistoryBtn = document.getElementById('closeHistoryBtn');
  const clearHistoryBtn = document.getElementById('clearHistoryBtn');

  historyToggleBtn.addEventListener('click', () => {
    renderHistoryList();
    historyDrawer.classList.remove('hidden');
  });

  closeHistoryBtn.addEventListener('click', () => {
    historyDrawer.classList.add('hidden');
  });

  historyDrawer.addEventListener('click', (e) => {
    if (e.target === historyDrawer) {
      historyDrawer.classList.add('hidden');
    }
  });

  clearHistoryBtn.addEventListener('click', () => {
    localStorage.removeItem(HISTORY_STORAGE_KEY);
    renderHistoryList();
    updateHistoryBadge();
    showToast('Summary history cleared.');
  });
}

function handleFileSelected(file) {
  selectedFile = file;
  document.getElementById('dropzoneEmptyState').classList.add('hidden');
  const preview = document.getElementById('filePreview');
  preview.classList.remove('hidden');

  document.getElementById('fileName').textContent = file.name;
  document.getElementById('fileSize').textContent = formatBytes(file.size);

  const iconContainer = document.getElementById('fileIconContainer');
  if (file.name.toLowerCase().endsWith('.pdf')) {
    iconContainer.innerHTML = '<i data-lucide="file-text" class="w-5 h-5"></i>';
  } else {
    iconContainer.innerHTML = '<i data-lucide="image" class="w-5 h-5"></i>';
  }
  if (window.lucide) lucide.createIcons();

  document.getElementById('generateBtn').disabled = false;
}

function clearSelectedFile() {
  selectedFile = null;
  document.getElementById('fileInput').value = '';
  document.getElementById('filePreview').classList.add('hidden');
  document.getElementById('dropzoneEmptyState').classList.remove('hidden');
  document.getElementById('generateBtn').disabled = true;
}

function loadSampleDocument(type) {
  let content = "";
  let name = "";
  let mime = "application/pdf";

  if (type === 'tech') {
    name = "Cloud_Architecture_Specification.pdf";
    content = "%PDF-1.4 sample\nSYSTEM ARCHITECTURE & SCALABILITY SPECIFICATION\n\n1. Abstract:\nThis specification outlines the next-generation microservices architecture built on Kubernetes and Spring Boot 3.4. The system is designed to achieve 99.999% uptime with sub-50ms p99 latency across distributed multi-region clusters.\n\n2. Key Architectural Decisions:\n- Asynchronous event streaming via Apache Kafka with idempotent consumer processing.\n- Real-time intelligent document processing using Spring AI and Gemini 2.5 Flash.\n- Distributed caching layer leveraging Redis Cluster with proactive TTL eviction.\n- Zero-trust security model enforcing mTLS authentication and OpenID Connect tokens.\n\n3. Scalability & Performance Benchmarks:\n- Peak load handling capacity: 50,000 requests per second (RPS).\n- End-to-end OCR processing latency: under 1.4 seconds for multi-page documents.\n- Disaster recovery RTO (Recovery Time Objective): < 2 minutes; RPO: zero data loss.\n\n4. Recommendations:\n- Conduct automated chaos engineering drills bi-weekly.\n- Implement distributed tracing with OpenTelemetry and Grafana Tempo.";
  } else if (type === 'memo') {
    name = "Q3_Strategic_Initiatives_Memo.pdf";
    content = "%PDF-1.4 sample\nEXECUTIVE MEMORANDUM\nTO: Senior Leadership Team\nFROM: Chief Technology Officer\nDATE: August 2026\nSUBJECT: Acceleration of AI-Driven Automation Initiatives\n\nExecutive Summary:\nOver the past two quarters, automated intelligence integration has decreased manual document review turnaround times by 68%. This memorandum recommends allocating $2.4M in capital expenditure toward expanding our Spring AI and multimodal Gemini workflow pipelines.\n\nKey Strategic Priorities:\n1. Enterprise Document Intelligence: Deploy automated summarization across legal, finance, and technical departments.\n2. Multimodal OCR Enhancement: Enable scanned receipt, invoice, and contract transcription.\n3. Governance & Quality Control: Establish automated safety filters, audit logs, and compliance verifications.\n\nTimeline & Deliverables:\n- Phase 1 (Q3): Production rollout of Document Summary Assistant.\n- Phase 2 (Q4): Full integration with internal ERP and knowledge repositories.\n\nExpected ROI: 240% cost reduction in document processing operations within 12 months.";
  } else {
    name = "Scanned_Vendor_Invoice.png";
    mime = "image/png";
    content = "INVOICE #INV-2026-8941\nVENDOR: Apex Cloud Solutions LLC\nBILL TO: Enterprise Operations Inc.\nDATE: August 15, 2026\n\nITEM DESCRIPTION             QTY    UNIT PRICE    TOTAL\n-------------------------------------------------------\n1. Cloud Infrastructure      12     $450.00       $5,400.00\n2. Spring AI License Tier    1      $1,200.00     $1,200.00\n3. Gemini Multimodal API     500k   $0.002/req    $1,000.00\n4. Managed Support Tier 1    1      $800.00       $800.00\n-------------------------------------------------------\nSUBTOTAL:                                         $8,400.00\nTAX (8.25%):                                      $693.00\nTOTAL DUE:                                        $9,093.00\n\nPAYMENT TERMS: Net 30 days. Remit to payment@apexcloud.io";
  }

  const blob = new Blob([content], { type: mime });
  const file = new File([blob], name, { type: mime });
  handleFileSelected(file);
  showToast(`Loaded sample: ${name}`);
}

function submitDocument() {
  if (!selectedFile) return;

  const focusArea = document.getElementById('focusSelect').value;
  const customInstructions = document.getElementById('customInstructions').value;

  const formData = new FormData();
  formData.append('file', selectedFile);
  formData.append('length', currentLength);
  formData.append('focus', focusArea);
  if (customInstructions.trim()) {
    formData.append('customInstructions', customInstructions.trim());
  }

  // UI state transition
  document.getElementById('emptyResultsState').classList.add('hidden');
  document.getElementById('resultsCard').classList.add('hidden');
  document.getElementById('loadingCard').classList.remove('hidden');

  // Animated progress steps
  const s1 = document.getElementById('step1');
  const s2 = document.getElementById('step2');
  const s3 = document.getElementById('step3');

  setTimeout(() => {
    s2.classList.remove('text-slate-400');
    s2.classList.add('text-indigo-600', 'font-medium');
    s2.querySelector('i').setAttribute('data-lucide', 'check-circle-2');
    if (window.lucide) lucide.createIcons();
  }, 600);

  setTimeout(() => {
    s3.classList.remove('text-slate-400');
    s3.classList.add('text-indigo-600', 'font-medium');
    s3.querySelector('i').setAttribute('data-lucide', 'loader');
    s3.querySelector('i').classList.add('animate-spin');
    if (window.lucide) lucide.createIcons();
  }, 1200);

  fetch('/api/documents/summarize', {
    method: 'POST',
    body: formData
  })
  .then(response => {
    if (!response.ok) {
      return response.json().then(err => { throw new Error(err.message || 'Error processing document'); });
    }
    return response.json();
  })
  .then(data => {
    document.getElementById('loadingCard').classList.add('hidden');
    displayResults(data);
    saveToHistory(data);
  })
  .catch(err => {
    document.getElementById('loadingCard').classList.add('hidden');
    document.getElementById('emptyResultsState').classList.remove('hidden');
    alert('Error: ' + err.message);
  });
}

function displayResults(data) {
  currentSummaryResponse = data;
  document.getElementById('resultsCard').classList.remove('hidden');

  // Metadata
  const meta = data.metadata || {};
  document.getElementById('resultDocTitle').textContent = meta.fileName || 'Processed Document';
  document.getElementById('resultDocMeta').textContent = 
    `${meta.fileType || 'Doc'} • ${meta.pageCount || 1} page(s) • ${meta.wordCount || 0} words • ${meta.processingTimeMs || 0}ms • ${meta.extractionMethod || 'Extracted'}`;

  // Markdown Summary
  const summaryEl = document.getElementById('summaryContent');
  if (window.marked && data.summaryMarkdown) {
    summaryEl.innerHTML = marked.parse(data.summaryMarkdown);
  } else {
    summaryEl.textContent = data.summaryMarkdown || 'No summary text returned.';
  }

  // Key Points
  const keyPointsContainer = document.getElementById('keyPointsList');
  keyPointsContainer.innerHTML = '';
  if (data.keyPoints && data.keyPoints.length > 0) {
    data.keyPoints.forEach((kp, idx) => {
      const item = document.createElement('div');
      item.className = 'p-3 rounded-xl bg-slate-50 border border-slate-200/80 flex items-start gap-3 text-xs text-slate-700 leading-relaxed hover:bg-slate-100/70 transition';
      item.innerHTML = `
        <span class="w-5 h-5 rounded-full bg-indigo-100 text-indigo-700 font-bold text-[10px] flex items-center justify-center shrink-0 mt-0.5">${idx + 1}</span>
        <span class="flex-1">${escapeHtml(kp)}</span>
      `;
      keyPointsContainer.appendChild(item);
    });
  } else {
    keyPointsContainer.innerHTML = '<p class="text-xs text-slate-400 italic">No key points extracted.</p>';
  }

  // Improvement Suggestions
  const suggestionsContainer = document.getElementById('suggestionsList');
  suggestionsContainer.innerHTML = '';
  const suggestionsBadge = document.getElementById('suggestionsBadge');
  
  if (data.improvementSuggestions && data.improvementSuggestions.length > 0) {
    suggestionsBadge.textContent = data.improvementSuggestions.length;
    data.improvementSuggestions.forEach(sug => {
      const severity = (sug.severity || 'MEDIUM').toUpperCase();
      let badgeClass = 'bg-amber-100 text-amber-800 border-amber-200';
      if (severity === 'HIGH') badgeClass = 'bg-rose-100 text-rose-800 border-rose-200';
      if (severity === 'LOW' || severity === 'INFO') badgeClass = 'bg-blue-100 text-blue-800 border-blue-200';

      const card = document.createElement('div');
      card.className = 'p-4 rounded-xl bg-white border border-slate-200 shadow-sm space-y-2 text-xs';
      card.innerHTML = `
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-2">
            <span class="px-2 py-0.5 rounded-md border text-[10px] font-bold ${badgeClass}">${severity}</span>
            <span class="font-bold text-slate-900">${escapeHtml(sug.title || sug.category)}</span>
          </div>
          <span class="text-[11px] font-medium text-slate-400">${escapeHtml(sug.category || 'General')}</span>
        </div>
        <p class="text-slate-700 leading-relaxed font-medium">${escapeHtml(sug.suggestion)}</p>
        ${sug.rationale ? `<p class="text-slate-500 text-[11px] italic bg-slate-50 p-2 rounded-lg border border-slate-100"><strong class="not-italic text-slate-600">Rationale:</strong> ${escapeHtml(sug.rationale)}</p>` : ''}
      `;
      suggestionsContainer.appendChild(card);
    });
  } else {
    suggestionsBadge.textContent = '0';
    suggestionsContainer.innerHTML = '<p class="text-xs text-slate-400 italic">No improvement suggestions found.</p>';
  }

  // Raw Text
  document.getElementById('rawTextContent').textContent = data.extractedText || 'No text extracted.';
  document.getElementById('rawTextStats').textContent = `Total characters: ${(data.extractedText || '').length} | Words: ${meta.wordCount || 0}`;

  if (window.lucide) {
    lucide.createIcons();
  }

  showToast('Document summarized successfully!');
}

function saveToHistory(data) {
  try {
    let history = JSON.parse(localStorage.getItem(HISTORY_STORAGE_KEY) || '[]');
    const record = {
      id: Date.now(),
      fileName: data.metadata?.fileName || 'Document',
      timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      data: data
    };
    history.unshift(record);
    if (history.length > 10) history = history.slice(0, 10);
    localStorage.setItem(HISTORY_STORAGE_KEY, JSON.stringify(history));
    updateHistoryBadge();
  } catch (e) {
    console.warn('Could not save to localStorage history', e);
  }
}

function updateHistoryBadge() {
  const history = JSON.parse(localStorage.getItem(HISTORY_STORAGE_KEY) || '[]');
  const badge = document.getElementById('historyCount');
  if (history.length > 0) {
    badge.textContent = history.length;
    badge.classList.remove('hidden');
  } else {
    badge.classList.add('hidden');
  }
}

function renderHistoryList() {
  const container = document.getElementById('historyList');
  const history = JSON.parse(localStorage.getItem(HISTORY_STORAGE_KEY) || '[]');

  if (history.length === 0) {
    container.innerHTML = '<p class="text-xs text-slate-400 text-center py-8">No previous summaries yet.</p>';
    return;
  }

  container.innerHTML = '';
  history.forEach(item => {
    const card = document.createElement('div');
    card.className = 'p-3 rounded-xl border border-slate-200 hover:border-indigo-300 hover:bg-indigo-50/30 cursor-pointer transition text-xs space-y-1';
    card.innerHTML = `
      <div class="flex items-center justify-between font-semibold text-slate-800">
        <span class="truncate max-w-[200px]">${escapeHtml(item.fileName)}</span>
        <span class="text-[10px] font-normal text-slate-400">${item.timestamp}</span>
      </div>
      <p class="text-[11px] text-slate-500 line-clamp-2">${escapeHtml(item.data.summaryMarkdown ? item.data.summaryMarkdown.replace(/[#*`_]/g, '') : '')}</p>
    `;
    card.addEventListener('click', () => {
      displayResults(item.data);
      document.getElementById('historyDrawer').classList.add('hidden');
      showToast(`Loaded summary for ${item.fileName}`);
    });
    container.appendChild(card);
  });
}

function showToast(message) {
  const toast = document.getElementById('toast');
  document.getElementById('toastMessage').textContent = message;
  toast.classList.remove('translate-y-20', 'opacity-0');
  toast.classList.add('translate-y-0', 'opacity-100');
  setTimeout(() => {
    toast.classList.remove('translate-y-0', 'opacity-100');
    toast.classList.add('translate-y-20', 'opacity-0');
  }, 2500);
}

function formatBytes(bytes, decimals = 1) {
  if (!+bytes) return '0 Bytes';
  const k = 1024;
  const dm = decimals < 0 ? 0 : decimals;
  const sizes = ['Bytes', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return `${parseFloat((bytes / Math.pow(k, i)).toFixed(dm))} ${sizes[i]}`;
}

function escapeHtml(text) {
  if (!text) return '';
  return text
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;");
}
