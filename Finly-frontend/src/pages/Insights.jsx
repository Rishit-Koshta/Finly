import { Send, TrendingUp, Gauge, Target, Sparkles, History } from "lucide-react";
import { ChevronLeft, ChevronRight, Plus } from "lucide-react";
import { useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";
import {
  getChatMessages,
  getChatConversations,
  getTrendInsight,
  getPredictionInsight,
  getBudgetSuggestion,
  sendChatMessage,
} from "../api/insights";
import Panel from "../components/Panel";
import { BUDGETABLE_CATEGORIES, CATEGORY_LABEL } from "../utils/categories";
import { extractErrorMessage } from "../utils/apiError";

function ResultCard({ children }) {
  return (
    <p className="mt-4 flex items-start gap-2.5 text-sm leading-relaxed text-ink-700 bg-line-200/40 border rule rounded-sm px-4 py-3">
      <Sparkles size={15} strokeWidth={2} className="text-accent-500 shrink-0 mt-0.5" />
      <span>{children}</span>
    </p>
  );
}

export default function Insights() {
  const { userId } = useAuth();
  const toast = useToast();

  const [conversationId, setConversationId] = useState(null);
  const [conversations, setConversations] = useState([]);
  const [chatMessages, setChatMessages] = useState([]);
  const [chatPage, setChatPage] = useState(null);
  const [chatLoading, setChatLoading] = useState(false);
  const [chatError, setChatError] = useState("");
  const [question, setQuestion] = useState("");
  const [asking, setAsking] = useState(false);

  useEffect(() => {
    if (!userId) {
      setConversationId(null);
      setConversations([]);
      setChatMessages([]);
      setChatPage(null);
      setChatError("");
      setChatLoading(false);
      return undefined;
    }

    let cancelled = false;
    const loadConversation = async () => {
      setChatLoading(true);
      setChatError("");
      try {
        const savedConversations = await getChatConversations();
        if (!cancelled) {
          setConversations(savedConversations);
          const savedConversationId = localStorage.getItem(`finly-ai-conversation:${userId}`);
          const selectedConversation = savedConversations.find(
            (conversation) => conversation.conversationId === savedConversationId
          ) || savedConversations[0];
          setConversationId(selectedConversation?.conversationId || null);
        }
      } catch (err) {
        if (!cancelled) {
          setChatError(extractErrorMessage(err, "Couldn't load this conversation."));
        }
      } finally {
        if (!cancelled) setChatLoading(false);
      }
    };

    loadConversation();
    return () => {
      cancelled = true;
    };
  }, [userId]);

  useEffect(() => {
    if (!userId || !conversationId) {
      setChatMessages([]);
      setChatPage(null);
      return undefined;
    }

    let cancelled = false;
    const loadMessages = async () => {
      setChatLoading(true);
      setChatError("");
      try {
        const firstPage = await getChatMessages(conversationId, 0);
        const latestPageNumber = Math.max(firstPage.totalPages - 1, 0);
        const latestPage =
          latestPageNumber === 0
            ? firstPage
            : await getChatMessages(conversationId, latestPageNumber);
        if (!cancelled) {
          setChatMessages(latestPage.messages);
          setChatPage(latestPage);
        }
      } catch (err) {
        if (!cancelled) {
          setChatError(extractErrorMessage(err, "Couldn't load this conversation."));
        }
      } finally {
        if (!cancelled) setChatLoading(false);
      }
    };

    loadMessages();
    return () => {
      cancelled = true;
    };
  }, [conversationId, userId]);

  // Trend
  const [trendCategory, setTrendCategory] = useState(BUDGETABLE_CATEGORIES[0]);
  const [trendResult, setTrendResult] = useState("");
  const [trendLoading, setTrendLoading] = useState(false);

  // Prediction
  const [prediction, setPrediction] = useState("");
  const [predictionLoading, setPredictionLoading] = useState(false);

  // Budget suggestion
  const [suggestionCategory, setSuggestionCategory] = useState(BUDGETABLE_CATEGORIES[0]);
  const [suggestion, setSuggestion] = useState("");
  const [suggestionLoading, setSuggestionLoading] = useState(false);

  const submitQuestion = async (e) => {
    e.preventDefault();
    if (!question.trim()) return;
    setAsking(true);
    setChatError("");
    try {
      const res = await sendChatMessage(conversationId, question.trim());
      setConversationId(res.conversationId);
      localStorage.setItem(`finly-ai-conversation:${userId}`, res.conversationId);
      setConversations(await getChatConversations());
      const latestPageNumber = Math.max(Math.ceil(res.totalMessages / 10) - 1, 0);
      const latestPage = await getChatMessages(res.conversationId, latestPageNumber);
      setChatMessages(latestPage.messages);
      setChatPage(latestPage);
      setQuestion("");
    } catch (err) {
      const message = extractErrorMessage(err, "The assistant couldn't answer that.");
      setChatError(message);
      toast.error(message);
    } finally {
      setAsking(false);
    }
  };

  const startNewConversation = () => {
    setConversationId(null);
    setChatMessages([]);
    setChatPage(null);
    setChatError("");
  };

  const selectConversation = (selectedId) => {
    setConversationId(selectedId);
    if (userId) {
      localStorage.setItem(`finly-ai-conversation:${userId}`, selectedId);
    }
  };

  const loadChatPage = async (pageNumber) => {
    if (!conversationId) return;
    setChatLoading(true);
    try {
      const page = await getChatMessages(conversationId, pageNumber);
      setChatMessages(page.messages);
      setChatPage(page);
    } catch (err) {
      const message = extractErrorMessage(err, "Couldn't load that page.");
      setChatError(message);
      toast.error(message);
    } finally {
      setChatLoading(false);
    }
  };

  const runTrend = async () => {
    setTrendLoading(true);
    setTrendResult("");
    try {
      const res = await getTrendInsight(userId, trendCategory);
      setTrendResult(res);
    } catch (err) {
      toast.error(extractErrorMessage(err, "Couldn't fetch that trend."));
    } finally {
      setTrendLoading(false);
    }
  };

  const runPrediction = async () => {
    setPredictionLoading(true);
    setPrediction("");
    try {
      const res = await getPredictionInsight(userId);
      setPrediction(res);
    } catch (err) {
      toast.error(extractErrorMessage(err, "Couldn't project this month."));
    } finally {
      setPredictionLoading(false);
    }
  };

  const runSuggestion = async () => {
    setSuggestionLoading(true);
    setSuggestion("");
    try {
      const res = await getBudgetSuggestion(userId, suggestionCategory);
      setSuggestion(res);
    } catch (err) {
      toast.error(extractErrorMessage(err, "Couldn't fetch a suggestion."));
    } finally {
      setSuggestionLoading(false);
    }
  };

  return (
    <div className="flex flex-col gap-6">
      <div>
        <p className="text-[11px] uppercase tracking-[0.2em] text-accent-600">The assistant</p>
        <h1 className="font-display text-2xl text-ink-700 mt-1">AI insights</h1>
        <p className="text-sm text-ink-700/55 mt-1 max-w-xl">
          Ask about your spending directly, or pull a quick read on a category's trend,
          this month's projected total, or how a category budget is holding up.
        </p>
      </div>

      <Panel eyebrow="Chat with Finly" title="Ask about your finances">
        {conversations.length > 0 && (
          <div className="mb-4">
            <p className="flex items-center gap-1.5 text-xs uppercase tracking-[0.15em] text-ink-700/55 mb-2">
              <History size={14} />
              Saved conversations
            </p>
            <div className="flex gap-2 overflow-x-auto pb-2">
              {conversations.map((conversation) => (
                <button
                  key={conversation.conversationId}
                  type="button"
                  onClick={() => selectConversation(conversation.conversationId)}
                  aria-pressed={conversation.conversationId === conversationId}
                  className={`min-w-44 max-w-64 text-left border rule rounded-sm px-3 py-2 transition-colors ${
                    conversation.conversationId === conversationId
                      ? "border-accent-500 bg-accent-500/10"
                      : "hover:border-accent-500/60"
                  }`}
                >
                  <span className="block truncate text-xs text-ink-700">
                    {conversation.lastMessage || "Conversation"}
                  </span>
                  <span className="block mt-1 text-[10px] text-ink-700/45">
                    {conversation.totalMessages} messages ·{" "}
                    {new Date(conversation.updatedAt).toLocaleDateString("en-IN")}
                  </span>
                </button>
              ))}
            </div>
          </div>
        )}
        <div className="flex justify-end mb-3">
          <button
            type="button"
            onClick={startNewConversation}
            className="flex items-center gap-1.5 text-xs uppercase tracking-wide text-ink-700/60 hover:text-accent-700"
          >
            <Plus size={14} />
            New conversation
          </button>
        </div>
        <div className="min-h-28 max-h-96 overflow-y-auto flex flex-col gap-3 border rule rounded-sm bg-canvas-50/50 p-4">
          {chatMessages.length === 0 && !chatLoading && (
            <p className="m-auto text-sm text-ink-700/50">
              Ask a question to start a conversation. Your chat history is saved to your account.
            </p>
          )}
          {chatMessages.map((message) => (
            <div
              key={message.id}
              className={`max-w-[90%] rounded-sm px-3 py-2 text-sm leading-relaxed whitespace-pre-wrap ${
                message.role === "USER"
                  ? "self-end bg-accent-500 text-canvas-50"
                  : "self-start bg-line-200/50 text-ink-700"
              }`}
            >
              {message.content}
            </div>
          ))}
          {chatLoading && <p className="text-sm text-ink-700/50">Loading conversation…</p>}
        </div>
        {chatError && <p role="alert" className="mt-2 text-sm text-wax-600">{chatError}</p>}
        {chatPage && chatPage.totalPages > 1 && (
          <div className="flex items-center justify-between mt-3 text-xs text-ink-700/60">
            <button
              type="button"
              disabled={chatLoading || chatPage.page === 0}
              onClick={() => loadChatPage(chatPage.page - 1)}
              className="flex items-center gap-1 disabled:opacity-40"
            >
              <ChevronLeft size={15} /> Older messages
            </button>
            <span>Page {chatPage.page + 1} of {chatPage.totalPages}</span>
            <button
              type="button"
              disabled={chatLoading || chatPage.last}
              onClick={() => loadChatPage(chatPage.page + 1)}
              className="flex items-center gap-1 disabled:opacity-40"
            >
              Newer messages <ChevronRight size={15} />
            </button>
          </div>
        )}
        <form onSubmit={submitQuestion} className="flex flex-col sm:flex-row gap-3 mt-4">
          <input
            value={question}
            onChange={(e) => setQuestion(e.target.value)}
            placeholder="e.g. Where am I overspending this month?"
            className="slip-input flex-1"
            maxLength={4000}
          />
          <button
            type="submit"
            disabled={asking || !question.trim()}
            className="flex items-center justify-center gap-1.5 font-display text-sm uppercase tracking-wide bg-accent-500 hover:bg-accent-600 disabled:opacity-60 text-canvas-50 rounded-sm px-6 py-2.5 transition-colors shrink-0"
          >
            <Send size={15} strokeWidth={2.25} />
            {asking ? "Thinking…" : "Ask"}
          </button>
        </form>
      </Panel>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <Panel eyebrow="Category trend" title="Compare to last month">
          <label className="flex flex-col gap-1.5">
            <span className="text-xs uppercase tracking-[0.15em] text-ink-700/55">Category</span>
            <select
              value={trendCategory}
              onChange={(e) => setTrendCategory(e.target.value)}
              className="slip-input slip-select"
            >
              {BUDGETABLE_CATEGORIES.map((c) => (
                <option key={c} value={c}>
                  {CATEGORY_LABEL[c]}
                </option>
              ))}
            </select>
          </label>
          <button
            onClick={runTrend}
            disabled={trendLoading}
            className="flex items-center justify-center gap-1.5 mt-4 w-full font-display text-sm uppercase tracking-wide border rule hover:border-accent-500 hover:text-accent-700 disabled:opacity-60 rounded-sm px-5 py-2.5 transition-colors"
          >
            <TrendingUp size={15} strokeWidth={2} />
            {trendLoading ? "Comparing…" : "Check trend"}
          </button>
          {trendResult && <ResultCard>{trendResult}</ResultCard>}
        </Panel>

        <Panel eyebrow="This month" title="Projected expense">
          <p className="text-sm text-ink-700/55">
            Projects your full-month total from what you've spent so far, at the current
            daily pace.
          </p>
          <button
            onClick={runPrediction}
            disabled={predictionLoading}
            className="flex items-center justify-center gap-1.5 mt-4 w-full font-display text-sm uppercase tracking-wide border rule hover:border-accent-500 hover:text-accent-700 disabled:opacity-60 rounded-sm px-5 py-2.5 transition-colors"
          >
            <Gauge size={15} strokeWidth={2} />
            {predictionLoading ? "Projecting…" : "Project this month"}
          </button>
          {prediction && <ResultCard>{prediction}</ResultCard>}
        </Panel>

        <Panel eyebrow="Budget check" title="Category budget suggestion">
          <label className="flex flex-col gap-1.5">
            <span className="text-xs uppercase tracking-[0.15em] text-ink-700/55">Category</span>
            <select
              value={suggestionCategory}
              onChange={(e) => setSuggestionCategory(e.target.value)}
              className="slip-input slip-select"
            >
              {BUDGETABLE_CATEGORIES.map((c) => (
                <option key={c} value={c}>
                  {CATEGORY_LABEL[c]}
                </option>
              ))}
            </select>
          </label>
          <button
            onClick={runSuggestion}
            disabled={suggestionLoading}
            className="flex items-center justify-center gap-1.5 mt-4 w-full font-display text-sm uppercase tracking-wide border rule hover:border-accent-500 hover:text-accent-700 disabled:opacity-60 rounded-sm px-5 py-2.5 transition-colors"
          >
            <Target size={15} strokeWidth={2} />
            {suggestionLoading ? "Checking…" : "Get suggestion"}
          </button>
          {suggestion && <ResultCard>{suggestion}</ResultCard>}
        </Panel>
      </div>
    </div>
  );
}
